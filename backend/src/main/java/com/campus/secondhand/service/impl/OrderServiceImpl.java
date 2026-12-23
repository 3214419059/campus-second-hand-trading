package com.campus.secondhand.service.impl;

import com.campus.secondhand.common.enums.ErrorMsg;
import com.campus.secondhand.entity.IdleItem;
import com.campus.secondhand.entity.Notification;
import com.campus.secondhand.entity.Order;
import com.campus.secondhand.entity.User;
import com.campus.secondhand.exception.BusinessException;
import com.campus.secondhand.mapper.IdleItemMapper;
import com.campus.secondhand.mapper.OrderMapper;
import com.campus.secondhand.mapper.UserMapper;
import com.campus.secondhand.security.LoginUser;
import com.campus.secondhand.security.SecurityUtils;
import com.campus.secondhand.service.NotificationService;
import com.campus.secondhand.service.OrderService;
import com.campus.secondhand.util.RedisCacheService;
import com.campus.secondhand.vo.PageVo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 校园二手交易订单状态机实现：
 * 0待卖家接单 -> 卖家接单(1, 锁定商品idleStatus=4) / 卖家拒绝(5) / 取消(4)
 * 1已接单待面交 -> 卖家确认交接(2) / 双方取消(4, 解锁恢复在售idleStatus=1) / 在线模拟支付
 * 2已交接待收货(或1面交直确) -> 买家确认收货(3, 自动标记商品已售出idleStatus=5并下架)
 */
@Service
public class OrderServiceImpl implements OrderService {

    @Resource
    private OrderMapper orderMapper;

    @Resource
    private IdleItemMapper idleItemMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private NotificationService notificationService;

    @Resource
    private RedisCacheService redisCacheService;

    private static final ConcurrentHashMap<Integer, ReentrantLock> LOCK_MAP = new ConcurrentHashMap<>();

    static {
        for (int i = 0; i < 100; i++) {
            LOCK_MAP.put(i, new ReentrantLock(true));
        }
    }

    private ReentrantLock lockForIdle(Long idleId) {
        int key = (int) (Math.abs(idleId == null ? 0L : idleId) % 100);
        return LOCK_MAP.computeIfAbsent(key, k -> new ReentrantLock(true));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addOrder(Order orderModel) {
        IdleItem target = idleItemMapper.selectByPrimaryKey(orderModel.getIdleId());
        if (target == null || target.getIdleStatus() == null || target.getIdleStatus() != 1) {
            throw new BusinessException(ErrorMsg.PARAM_ERROR, "商品已锁定、售出或下架，暂不可下单");
        }
        if (target.getUserId().equals(orderModel.getUserId())) {
            throw new BusinessException(ErrorMsg.PARAM_ERROR, "不能购买自己发布的商品");
        }
        if (orderMapper.countPendingByUserAndIdle(orderModel.getUserId(), orderModel.getIdleId()) > 0) {
            throw new BusinessException(ErrorMsg.REPEAT_COMMIT_ERROR, "您已对该商品提交过订单，请等待卖家接单");
        }
        if (orderModel.getTradeType() == null) {
            orderModel.setTradeType(Order.TRADE_TYPE_FACE_TO_FACE);
        }
        orderModel.setOrderStatus(Order.STATUS_PENDING_ACCEPT);
        orderModel.setPaymentStatus((byte) 0);
        if (orderModel.getCreateTime() == null) {
            orderModel.setCreateTime(new Date());
        }

        boolean ok = orderMapper.insert(orderModel) == 1;
        if (ok) {
            redisCacheService.evictStatsTrading();
            User buyer = userMapper.selectByPrimaryKey(orderModel.getUserId());
            String buyerName = buyer != null && StringUtils.hasText(buyer.getNickname()) ? buyer.getNickname() : "校园买家";
            String tradeLabel = Objects.equals(orderModel.getTradeType(), Order.TRADE_TYPE_ONLINE_PAY) ? "在线模拟支付" : "校内当面交易";
            notificationService.notify(
                    target.getUserId(),
                    Notification.TYPE_ORDER,
                    "收到新订单，请及时接单",
                    String.format("买家「%s」下单了《%s》（¥%s，%s），接单后将自动锁定该商品。",
                            buyerName, target.getIdleName(), orderModel.getOrderPrice(), tradeLabel),
                    orderModel.getId(),
                    "/order?id=" + orderModel.getId()
            );
        }
        return ok;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Order acceptOrder(Long orderId, Long sellerId) {
        Order order = requireOrder(orderId);
        ReentrantLock lock = lockForIdle(order.getIdleId());
        lock.lock();
        try {
            order = requireOrder(orderId);
            IdleItem item = requireItem(order.getIdleId());
            if (!item.getUserId().equals(sellerId)) {
                throw new BusinessException(ErrorMsg.FORBIDDEN, "仅商品卖家可以接单");
            }
            if (!Objects.equals(order.getOrderStatus(), Order.STATUS_PENDING_ACCEPT)) {
                throw new BusinessException(ErrorMsg.ORDER_STATUS_ERROR, "仅待接单状态的订单可以接单");
            }
            if (item.getIdleStatus() == null || item.getIdleStatus() != 1) {
                throw new BusinessException(ErrorMsg.ORDER_STATUS_ERROR, "商品当前非在售状态，无法锁定接单");
            }

            // 1. 锁定商品（idle_status = 4）
            IdleItem lockItem = new IdleItem();
            lockItem.setId(item.getId());
            lockItem.setIdleStatus((byte) 4);
            if (idleItemMapper.updateByPrimaryKeySelective(lockItem) != 1) {
                throw new BusinessException(ErrorMsg.SYSTEM_ERROR, "商品锁定失败");
            }
            redisCacheService.evictIdleDetail(item.getId());
            redisCacheService.bumpIdleListVersion();
            redisCacheService.evictUserProfile(item.getUserId());
            redisCacheService.evictStatsTrading();

            // 2. 更新订单为已接单待面交
            Order update = new Order();
            update.setId(order.getId());
            update.setOrderStatus(Order.STATUS_ACCEPTED_MEETUP);
            update.setAcceptTime(new Date());
            orderMapper.updateByPrimaryKeySelective(update);

            // 3. 自动拒绝同一商品的其他待接单订单，防止一物多卖
            List<Order> pendingOthers = orderMapper.findPendingOrdersByIdleId(item.getId());
            for (Order other : pendingOthers) {
                if (!other.getId().equals(order.getId())) {
                    Order closeOther = new Order();
                    closeOther.setId(other.getId());
                    closeOther.setOrderStatus(Order.STATUS_REJECTED);
                    closeOther.setCancelReason("卖家已接受其他同学的订单，商品已锁定");
                    orderMapper.updateByPrimaryKeySelective(closeOther);

                    notificationService.notify(
                            other.getUserId(),
                            Notification.TYPE_ORDER,
                            "商品已被其他同学抢先锁定",
                            String.format("您申请的《%s》已被卖家接单锁定给其他同学，该订单已自动关闭。", item.getIdleName()),
                            other.getId(),
                            "/order?id=" + other.getId()
                    );
                }
            }

            // 4. 推送给买家：卖家已接单锁定
            notificationService.notify(
                    order.getUserId(),
                    Notification.TYPE_ORDER,
                    "卖家已接单并锁定商品",
                    String.format("卖家已接受《%s》订单并锁定商品，请按校内约定地点与时间当面验货自提。", item.getIdleName()),
                    order.getId(),
                    "/order?id=" + order.getId()
            );

            return getOrder(orderId);
        } finally {
            lock.unlock();
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Order rejectOrder(Long orderId, Long sellerId, String reason) {
        Order order = requireOrder(orderId);
        IdleItem item = requireItem(order.getIdleId());
        if (!item.getUserId().equals(sellerId)) {
            throw new BusinessException(ErrorMsg.FORBIDDEN, "仅商品卖家可以拒绝订单");
        }
        if (!Objects.equals(order.getOrderStatus(), Order.STATUS_PENDING_ACCEPT)) {
            throw new BusinessException(ErrorMsg.ORDER_STATUS_ERROR, "仅待接单状态的订单可以拒绝");
        }

        String finalReason = StringUtils.hasText(reason) ? reason.trim() : "卖家暂不方便交易";
        Order update = new Order();
        update.setId(orderId);
        update.setOrderStatus(Order.STATUS_REJECTED);
        update.setCancelReason(finalReason);
        orderMapper.updateByPrimaryKeySelective(update);

        notificationService.notify(
                order.getUserId(),
                Notification.TYPE_ORDER,
                "订单已被卖家拒绝",
                String.format("您下单的《%s》已被卖家拒绝，原因：%s", item.getIdleName(), finalReason),
                orderId,
                "/order?id=" + orderId
        );
        return getOrder(orderId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Order cancelOrder(Long orderId, Long operatorId, boolean isAdmin, String reason) {
        Order order = requireOrder(orderId);
        ReentrantLock lock = lockForIdle(order.getIdleId());
        lock.lock();
        try {
            order = requireOrder(orderId);
            IdleItem item = idleItemMapper.selectByPrimaryKey(order.getIdleId());
            boolean isBuyer = order.getUserId().equals(operatorId);
            boolean isSeller = item != null && item.getUserId().equals(operatorId);
            if (!isAdmin && !isBuyer && !isSeller) {
                throw new BusinessException(ErrorMsg.FORBIDDEN, "无权取消该订单");
            }

            byte prevStatus = order.getOrderStatus() == null ? 0 : order.getOrderStatus();
            if (prevStatus == Order.STATUS_COMPLETED || prevStatus == Order.STATUS_CANCELED || prevStatus == Order.STATUS_REJECTED) {
                throw new BusinessException(ErrorMsg.ORDER_STATUS_ERROR, "该订单已结束，无法取消");
            }
            if (prevStatus == Order.STATUS_DELIVERED && !isAdmin) {
                throw new BusinessException(ErrorMsg.ORDER_STATUS_ERROR, "卖家已确认交接，如需处理纠纷请发起交易纠纷反馈");
            }
            if (prevStatus == Order.STATUS_PENDING_ACCEPT && isSeller && !isAdmin) {
                // 卖家对待接单订单直接走拒绝语义
                return rejectOrder(orderId, operatorId, reason);
            }

            String roleText = isBuyer ? "买家主动取消" : (isSeller ? "卖家取消交易" : "管理员取消");
            String finalReason = StringUtils.hasText(reason) ? (roleText + "：" + reason.trim()) : roleText;

            Order update = new Order();
            update.setId(orderId);
            update.setOrderStatus(Order.STATUS_CANCELED);
            update.setCancelReason(finalReason);
            orderMapper.updateByPrimaryKeySelective(update);

            // 若之前已接单锁定（或兼容旧流程的下架状态），取消时自动解锁商品恢复在售
            boolean unlocked = false;
            if (item != null && prevStatus == Order.STATUS_ACCEPTED_MEETUP && Objects.equals(item.getIdleStatus(), (byte) 4)) {
                IdleItem restore = new IdleItem();
                restore.setId(item.getId());
                restore.setIdleStatus((byte) 1);
                idleItemMapper.updateByPrimaryKeySelective(restore);
                unlocked = true;
                redisCacheService.evictIdleDetail(item.getId());
                redisCacheService.bumpIdleListVersion();
                redisCacheService.evictUserProfile(item.getUserId());
            }
            redisCacheService.evictStatsTrading();

            if (item != null) {
                Long notifyUserId = isBuyer ? item.getUserId() : order.getUserId();
                String extra = unlocked ? "，商品已自动解锁并重新上架。" : "。";
                notificationService.notify(
                        notifyUserId,
                        Notification.TYPE_ORDER,
                        "订单已取消",
                        String.format("《%s》订单已取消（%s）%s", item.getIdleName(), finalReason, extra),
                        orderId,
                        "/order?id=" + orderId
                );
            }
            return getOrder(orderId);
        } finally {
            lock.unlock();
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Order payOrder(Long orderId, Long buyerId, String paymentWay) {
        Order order = requireOrder(orderId);
        if (!order.getUserId().equals(buyerId)) {
            throw new BusinessException(ErrorMsg.FORBIDDEN, "仅买家本人可以支付该订单");
        }
        byte status = order.getOrderStatus() == null ? 0 : order.getOrderStatus();
        if (status != Order.STATUS_PENDING_ACCEPT && status != Order.STATUS_ACCEPTED_MEETUP) {
            throw new BusinessException(ErrorMsg.ORDER_STATUS_ERROR, "当前订单状态不可支付");
        }
        if (Objects.equals(order.getPaymentStatus(), (byte) 1)) {
            return getOrder(orderId);
        }

        Order update = new Order();
        update.setId(orderId);
        update.setPaymentStatus((byte) 1);
        update.setPaymentWay(StringUtils.hasText(paymentWay) ? paymentWay.trim() : "支付宝");
        update.setPaymentTime(new Date());
        update.setTradeType(Order.TRADE_TYPE_ONLINE_PAY);
        orderMapper.updateByPrimaryKeySelective(update);

        IdleItem item = idleItemMapper.selectByPrimaryKey(order.getIdleId());
        if (item != null) {
            notificationService.notify(
                    item.getUserId(),
                    Notification.TYPE_ORDER,
                    "买家已完成在线支付",
                    String.format("《%s》订单买家已支付 ¥%s，请及时跟进接单或校内当面交接。", item.getIdleName(), order.getOrderPrice()),
                    orderId,
                    "/order?id=" + orderId
            );
        }
        return getOrder(orderId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Order deliverOrder(Long orderId, Long sellerId) {
        Order order = requireOrder(orderId);
        IdleItem item = requireItem(order.getIdleId());
        if (!item.getUserId().equals(sellerId)) {
            throw new BusinessException(ErrorMsg.FORBIDDEN, "仅商品卖家可以确认当面交接");
        }
        if (!Objects.equals(order.getOrderStatus(), Order.STATUS_ACCEPTED_MEETUP)) {
            throw new BusinessException(ErrorMsg.ORDER_STATUS_ERROR, "请先接单锁定商品后再确认当面交接");
        }

        Order update = new Order();
        update.setId(orderId);
        update.setOrderStatus(Order.STATUS_DELIVERED);
        update.setDeliverTime(new Date());
        orderMapper.updateByPrimaryKeySelective(update);

        notificationService.notify(
                order.getUserId(),
                Notification.TYPE_ORDER,
                "卖家已确认交接，请确认收货",
                String.format("卖家已确认交付《%s》，请当面验货无误后点击“确认收货”完成交易。", item.getIdleName()),
                orderId,
                "/order?id=" + orderId
        );
        return getOrder(orderId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Order confirmReceipt(Long orderId, Long buyerId) {
        Order order = requireOrder(orderId);
        ReentrantLock lock = lockForIdle(order.getIdleId());
        lock.lock();
        try {
            order = requireOrder(orderId);
            IdleItem item = requireItem(order.getIdleId());
            if (!order.getUserId().equals(buyerId)) {
                throw new BusinessException(ErrorMsg.FORBIDDEN, "仅买家本人可以确认收货");
            }
            byte status = order.getOrderStatus() == null ? 0 : order.getOrderStatus();
            if (status != Order.STATUS_ACCEPTED_MEETUP && status != Order.STATUS_DELIVERED) {
                throw new BusinessException(ErrorMsg.ORDER_STATUS_ERROR, "当前订单状态不可确认收货");
            }

            Date now = new Date();
            Order update = new Order();
            update.setId(orderId);
            update.setOrderStatus(Order.STATUS_COMPLETED);
            update.setFinishTime(now);
            if (order.getDeliverTime() == null) {
                update.setDeliverTime(now);
            }
            if (order.getPaymentStatus() == null || order.getPaymentStatus() == 0) {
                update.setPaymentStatus((byte) 1);
                update.setPaymentWay("校内当面交易");
                update.setPaymentTime(now);
            }
            orderMapper.updateByPrimaryKeySelective(update);

            // 确认收货：自动标记商品为「已售出(5)」并下架
            IdleItem soldItem = new IdleItem();
            soldItem.setId(item.getId());
            soldItem.setIdleStatus((byte) 5);
            idleItemMapper.updateByPrimaryKeySelective(soldItem);
            redisCacheService.evictIdleDetail(item.getId());
            redisCacheService.bumpIdleListVersion();
            redisCacheService.evictUserProfile(item.getUserId());
            redisCacheService.evictUserProfile(order.getUserId());
            redisCacheService.evictStatsTrading();
            redisCacheService.evictStatsCategory();

            notificationService.notify(
                    item.getUserId(),
                    Notification.TYPE_ORDER,
                    "交易完成，商品已自动标记售出",
                    String.format("买家已确认收货，《%s》订单已完成并自动标记为“已售出”下架，欢迎前往订单页评价买家！", item.getIdleName()),
                    orderId,
                    "/order?id=" + orderId
            );
            return getOrder(orderId);
        } finally {
            lock.unlock();
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Order updateMeetupInfo(Long orderId, Long operatorId, String meetupTime, String orderRemark) {
        Order order = requireOrder(orderId);
        IdleItem item = requireItem(order.getIdleId());
        boolean isParty = order.getUserId().equals(operatorId) || item.getUserId().equals(operatorId);
        if (!isParty) {
            throw new BusinessException(ErrorMsg.FORBIDDEN, "无权修改该订单信息");
        }
        byte status = order.getOrderStatus() == null ? 0 : order.getOrderStatus();
        if (status != Order.STATUS_PENDING_ACCEPT && status != Order.STATUS_ACCEPTED_MEETUP) {
            throw new BusinessException(ErrorMsg.ORDER_STATUS_ERROR, "当前订单状态不可修改自提约定");
        }
        Order update = new Order();
        update.setId(orderId);
        if (meetupTime != null) {
            update.setMeetupTime(meetupTime.trim());
        }
        if (orderRemark != null) {
            update.setOrderRemark(orderRemark.trim());
        }
        orderMapper.updateByPrimaryKeySelective(update);
        return getOrder(orderId);
    }

    /**
     * 兼容旧 /order/update 接口，内部统一收口到带权限与状态校验的新状态机
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateOrder(Order orderModel) {
        if (orderModel == null || orderModel.getId() == null) {
            return false;
        }
        LoginUser loginUser = SecurityUtils.getCurrentLoginUser();
        if (loginUser == null) {
            throw new BusinessException(ErrorMsg.TOKEN_INVALID);
        }
        Order existing = requireOrder(orderModel.getId());
        IdleItem item = requireItem(existing.getIdleId());
        boolean isBuyer = existing.getUserId().equals(loginUser.getId());
        boolean isSeller = item.getUserId().equals(loginUser.getId());

        if (Objects.equals(orderModel.getPaymentStatus(), (byte) 1) && isBuyer) {
            payOrder(orderModel.getId(), loginUser.getId(), orderModel.getPaymentWay());
            return true;
        }
        if (orderModel.getOrderStatus() != null) {
            byte target = orderModel.getOrderStatus();
            if (target == Order.STATUS_ACCEPTED_MEETUP && isSeller) {
                acceptOrder(orderModel.getId(), loginUser.getId());
                return true;
            }
            if (target == Order.STATUS_REJECTED && isSeller) {
                rejectOrder(orderModel.getId(), loginUser.getId(), orderModel.getCancelReason());
                return true;
            }
            if (target == Order.STATUS_DELIVERED && isSeller) {
                deliverOrder(orderModel.getId(), loginUser.getId());
                return true;
            }
            if (target == Order.STATUS_COMPLETED && isBuyer) {
                confirmReceipt(orderModel.getId(), loginUser.getId());
                return true;
            }
            if (target == Order.STATUS_CANCELED) {
                cancelOrder(orderModel.getId(), loginUser.getId(), loginUser.isAdmin(), orderModel.getCancelReason());
                return true;
            }
            throw new BusinessException(ErrorMsg.ORDER_STATUS_ERROR, "无权执行或不允许的订单状态变更");
        }
        if (orderModel.getMeetupTime() != null || orderModel.getOrderRemark() != null) {
            updateMeetupInfo(orderModel.getId(), loginUser.getId(), orderModel.getMeetupTime(), orderModel.getOrderRemark());
            return true;
        }
        return false;
    }

    @Override
    public Order getOrder(Long id) {
        Order order = orderMapper.selectByPrimaryKey(id);
        if (order == null) {
            return null;
        }
        attachRelations(List.of(order));
        return order;
    }

    @Override
    public PageVo<Order> findOrderByNumber(String searchValue, int page, int nums) {
        List<Order> list = orderMapper.getOrderByNumber(searchValue, (page - 1) * nums, nums);
        attachRelations(list);
        return new PageVo<>(list, list.size());
    }

    @Override
    public List<Order> getMyOrder(Long userId) {
        List<Order> list = orderMapper.getMyOrder(userId);
        attachRelations(list);
        return list;
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public List<Order> getMySoldIdle(Long userId) {
        List<IdleItem> items = idleItemMapper.getAllIdleItem(userId);
        if (items == null || items.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> idleIdList = items.stream().map(IdleItem::getId).toList();
        List<Order> orderList = orderMapper.findOrderByIdleIdList(idleIdList);
        if (orderList == null || orderList.isEmpty()) {
            return Collections.emptyList();
        }
        attachRelations(orderList);
        return orderList;
    }

    @Override
    public PageVo<Order> getAllOrder(int page, int nums) {
        List<Order> list = orderMapper.getAllOrder((page - 1) * nums, nums);
        attachRelations(list);
        int count = orderMapper.countAllOrder();
        return new PageVo<>(list, count);
    }

    @Override
    public boolean deleteOrder(long id) {
        boolean ok = orderMapper.deleteByPrimaryKey(id) == 1;
        if (ok) {
            redisCacheService.evictStatsTrading();
        }
        return ok;
    }

    @Override
    public int getTotalOrderCount() {
        return orderMapper.countAllOrder();
    }

    @Override
    public BigDecimal getTotalOrderAmount() {
        return orderMapper.getTotalOrderAmount();
    }

    @Override
    public int getCurrentMonthOrderCount() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        Date startDate = calendar.getTime();
        calendar.add(Calendar.MONTH, 1);
        Date endDate = calendar.getTime();
        return orderMapper.getOrderCountByDateRange(startDate, endDate);
    }

    @Override
    public BigDecimal getCurrentMonthOrderAmount() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        Date startDate = calendar.getTime();
        calendar.add(Calendar.MONTH, 1);
        Date endDate = calendar.getTime();
        return orderMapper.getOrderAmountByDateRange(startDate, endDate);
    }

    @Override
    public List<Map<String, Object>> getMonthlyOrderStatistics() {
        List<Map<String, Object>> result = new ArrayList<>();
        SimpleDateFormat monthFormat = new SimpleDateFormat("yyyy-MM");
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        for (int i = 0; i < 6; i++) {
            Date endDate = calendar.getTime();
            calendar.add(Calendar.MONTH, -1);
            Date startDate = calendar.getTime();
            int orderCount = orderMapper.getOrderCountByDateRange(startDate, endDate);
            BigDecimal orderAmount = orderMapper.getOrderAmountByDateRange(startDate, endDate);

            Map<String, Object> monthData = new HashMap<>();
            monthData.put("month", monthFormat.format(endDate));
            monthData.put("orderCount", orderCount);
            monthData.put("orderAmount", orderAmount);
            result.add(0, monthData);
            calendar.add(Calendar.MONTH, -1);
        }
        return result;
    }

    private Order requireOrder(Long orderId) {
        Order order = orderMapper.selectByPrimaryKey(orderId);
        if (order == null) {
            throw new BusinessException(ErrorMsg.PARAM_ERROR, "订单不存在");
        }
        return order;
    }

    private IdleItem requireItem(Long idleId) {
        IdleItem item = idleItemMapper.selectByPrimaryKey(idleId);
        if (item == null) {
            throw new BusinessException(ErrorMsg.PARAM_ERROR, "关联商品不存在");
        }
        return item;
    }

    private void attachRelations(List<Order> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        Set<Long> idleIds = new LinkedHashSet<>();
        Set<Long> userIds = new LinkedHashSet<>();
        for (Order o : list) {
            if (o.getIdleId() != null) idleIds.add(o.getIdleId());
            if (o.getUserId() != null) userIds.add(o.getUserId());
        }
        Map<Long, IdleItem> idleMap = new HashMap<>();
        if (!idleIds.isEmpty()) {
            for (IdleItem it : idleItemMapper.findIdleByList(new ArrayList<>(idleIds))) {
                idleMap.put(it.getId(), it);
                if (it.getUserId() != null) {
                    userIds.add(it.getUserId());
                }
            }
        }
        Map<Long, User> userMap = new HashMap<>();
        if (!userIds.isEmpty()) {
            for (User u : userMapper.findUserByList(new ArrayList<>(userIds))) {
                userMap.put(u.getId(), sanitizePublicUser(u));
            }
        }
        for (Order o : list) {
            o.setUser(userMap.get(o.getUserId()));
            IdleItem item = idleMap.get(o.getIdleId());
            if (item != null) {
                item.setUser(userMap.get(item.getUserId()));
                o.setIdleItem(item);
            }
        }
    }

    private User sanitizePublicUser(User raw) {
        if (raw == null) return null;
        User u = new User();
        u.setId(raw.getId());
        u.setNickname(raw.getNickname());
        u.setAvatar(raw.getAvatar());
        u.setCollege(raw.getCollege());
        u.setAuthStatus(raw.getAuthStatus());
        u.setCreditScore(raw.getCreditScore());
        u.setSignInTime(raw.getSignInTime());
        return u;
    }
}
