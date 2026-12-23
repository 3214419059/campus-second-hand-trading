package com.campus.secondhand.service.impl;

import com.campus.secondhand.common.enums.ErrorMsg;
import com.campus.secondhand.dto.ReportCreateDTO;
import com.campus.secondhand.dto.ReportHandleDTO;
import com.campus.secondhand.entity.IdleItem;
import com.campus.secondhand.entity.Notification;
import com.campus.secondhand.entity.Order;
import com.campus.secondhand.entity.Report;
import com.campus.secondhand.entity.User;
import com.campus.secondhand.exception.BusinessException;
import com.campus.secondhand.mapper.IdleItemMapper;
import com.campus.secondhand.mapper.OrderMapper;
import com.campus.secondhand.mapper.ReportMapper;
import com.campus.secondhand.mapper.UserMapper;
import com.campus.secondhand.service.NotificationService;
import com.campus.secondhand.service.ReportService;
import com.campus.secondhand.service.UserService;
import com.campus.secondhand.util.RedisCacheService;
import com.campus.secondhand.vo.PageVo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class ReportServiceImpl implements ReportService {

    @Resource
    private ReportMapper reportMapper;

    @Resource
    private IdleItemMapper idleItemMapper;

    @Resource
    private OrderMapper orderMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private UserService userService;

    @Resource
    private NotificationService notificationService;

    @Resource
    private RedisCacheService redisCacheService;

    @Override
    public Report submitReport(Long reporterId, ReportCreateDTO dto) {
        Report report = new Report();
        report.setReporterId(reporterId);

        if (dto.getOrderId() != null) {
            // 交易纠纷举报场景
            Order order = orderMapper.selectByPrimaryKey(dto.getOrderId());
            if (order == null) {
                throw new BusinessException(ErrorMsg.REPORT_ERROR, "关联订单不存在");
            }
            IdleItem item = idleItemMapper.selectByPrimaryKey(order.getIdleId());
            if (item == null) {
                throw new BusinessException(ErrorMsg.REPORT_ERROR, "订单关联商品不存在");
            }
            boolean isBuyer = order.getUserId().equals(reporterId);
            boolean isSeller = item.getUserId().equals(reporterId);
            if (!isBuyer && !isSeller) {
                throw new BusinessException(ErrorMsg.FORBIDDEN, "仅订单交易双方可发起交易纠纷举报");
            }
            report.setOrderId(order.getId());
            report.setIdleId(item.getId());
            report.setTargetUserId(isBuyer ? item.getUserId() : order.getUserId());
            report.setReportScene(Report.SCENE_ORDER_DISPUTE);
        } else {
            // 违规商品反馈场景
            if (dto.getIdleId() == null) {
                throw new BusinessException(ErrorMsg.REPORT_ERROR, "被举报商品ID不能为空");
            }
            IdleItem item = idleItemMapper.selectByPrimaryKey(dto.getIdleId());
            if (item == null) {
                throw new BusinessException(ErrorMsg.REPORT_ERROR, "被举报商品不存在");
            }
            if (item.getUserId().equals(reporterId)) {
                throw new BusinessException(ErrorMsg.REPORT_ERROR, "不能举报自己发布的商品");
            }
            report.setIdleId(item.getId());
            report.setTargetUserId(item.getUserId());
            report.setReportScene(Report.SCENE_IDLE_VIOLATION);
        }

        report.setReasonType(dto.getReasonType().trim());
        report.setReasonDetail(dto.getReasonDetail().trim());
        report.setEvidenceUrls(dto.getEvidenceUrls());
        report.setStatus((byte) 0);
        report.setCreateTime(new Date());
        reportMapper.insert(report);
        return report;
    }

    @Override
    public List<Report> getMyReports(Long reporterId) {
        List<Report> list = reportMapper.selectByReporterId(reporterId);
        attachRelations(list);
        return list;
    }

    @Override
    public PageVo<Report> getAdminReportList(Integer status, int page, int nums) {
        List<Report> list = reportMapper.selectByStatus(status, (page - 1) * nums, nums);
        attachRelations(list);
        int count = reportMapper.countByStatus(status);
        return new PageVo<>(list, count);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean handleReport(Long adminId, ReportHandleDTO dto) {
        Report existing = reportMapper.selectByPrimaryKey(dto.getId());
        if (existing == null) {
            throw new BusinessException(ErrorMsg.REPORT_ERROR, "举报记录不存在");
        }
        if (dto.getStatus() != 1 && dto.getStatus() != 2) {
            throw new BusinessException(ErrorMsg.PARAM_ERROR, "处理状态仅支持成立(1)或驳回(2)");
        }
        String remark = dto.getHandleRemark() != null ? dto.getHandleRemark().trim() : "";
        Report update = new Report();
        update.setId(dto.getId());
        update.setStatus(dto.getStatus());
        update.setHandleRemark(remark);
        update.setHandlerId(adminId);
        update.setHandleTime(new Date());
        boolean ok = reportMapper.updateHandleStatus(update) == 1;

        if (ok) {
            IdleItem item = idleItemMapper.selectByPrimaryKey(existing.getIdleId());
            String sceneLabel = Report.SCENE_ORDER_DISPUTE.equals(existing.getReportScene()) ? "交易纠纷" : "违规商品反馈";
            if (dto.getStatus() == 1) {
                // 仅当商品仍在售时违规下架（避免覆盖已售出/已锁定状态）
                if (item != null && Objects.equals(item.getIdleStatus(), (byte) 1)) {
                    IdleItem offlineItem = new IdleItem();
                    offlineItem.setId(existing.getIdleId());
                    offlineItem.setIdleStatus((byte) 2);
                    idleItemMapper.updateByPrimaryKeySelective(offlineItem);
                    redisCacheService.evictIdleDetail(existing.getIdleId());
                    redisCacheService.bumpIdleListVersion();
                    redisCacheService.evictUserProfile(existing.getTargetUserId());
                    redisCacheService.evictStatsCategory();
                }

                int deduct = (dto.getDeductCredit() != null && dto.getDeductCredit() > 0) ? dto.getDeductCredit() : 10;
                userService.adjustCreditScore(existing.getTargetUserId(), -deduct);

                notificationService.notify(
                        existing.getTargetUserId(),
                        Notification.TYPE_SYSTEM,
                        sceneLabel + "核实成立，信用分已扣除",
                        String.format("您被反馈的「%s」经核实成立，已扣除 %d 信用分。处理说明：%s",
                                existing.getReasonType(), deduct, remark),
                        existing.getId(),
                        "/me"
                );
            }
            notificationService.notify(
                    existing.getReporterId(),
                    Notification.TYPE_SYSTEM,
                    "您提交的" + sceneLabel + "已有处理结果",
                    String.format("裁决结果：%s。处理说明：%s",
                            dto.getStatus() == 1 ? "核实成立并已处罚" : "已驳回", remark),
                    existing.getId(),
                    "/me?tab=9"
            );
        }
        return ok;
    }

    private void attachRelations(List<Report> list) {
        if (list == null || list.isEmpty()) return;
        Set<Long> uids = new HashSet<>();
        Set<Long> iids = new HashSet<>();
        Set<Long> oids = new HashSet<>();
        for (Report r : list) {
            if (r.getReporterId() != null) uids.add(r.getReporterId());
            if (r.getTargetUserId() != null) uids.add(r.getTargetUserId());
            if (r.getIdleId() != null) iids.add(r.getIdleId());
            if (r.getOrderId() != null) oids.add(r.getOrderId());
        }
        Map<Long, User> userMap = new HashMap<>();
        if (!uids.isEmpty()) {
            for (User u : userMapper.findUserByList(new ArrayList<>(uids))) {
                User pub = new User();
                pub.setId(u.getId());
                pub.setNickname(u.getNickname());
                pub.setAvatar(u.getAvatar());
                pub.setCreditScore(u.getCreditScore());
                userMap.put(u.getId(), pub);
            }
        }
        Map<Long, IdleItem> idleMap = new HashMap<>();
        if (!iids.isEmpty()) {
            for (IdleItem i : idleItemMapper.findIdleByList(new ArrayList<>(iids))) {
                idleMap.put(i.getId(), i);
            }
        }
        Map<Long, Order> orderMap = new HashMap<>();
        for (Long oid : oids) {
            Order o = orderMapper.selectByPrimaryKey(oid);
            if (o != null) orderMap.put(oid, o);
        }
        for (Report r : list) {
            r.setReporter(userMap.get(r.getReporterId()));
            r.setTargetUser(userMap.get(r.getTargetUserId()));
            r.setIdleItem(idleMap.get(r.getIdleId()));
            if (r.getOrderId() != null) {
                r.setOrder(orderMap.get(r.getOrderId()));
            }
        }
    }
}
