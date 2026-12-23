package com.campus.secondhand.service.impl;

import com.campus.secondhand.common.enums.ErrorMsg;
import com.campus.secondhand.config.CampusAuthProperties;
import com.campus.secondhand.entity.IdleItem;
import com.campus.secondhand.entity.Order;
import com.campus.secondhand.entity.OrderReview;
import com.campus.secondhand.entity.User;
import com.campus.secondhand.exception.BusinessException;
import com.campus.secondhand.mapper.IdleItemMapper;
import com.campus.secondhand.mapper.OrderMapper;
import com.campus.secondhand.mapper.OrderReviewMapper;
import com.campus.secondhand.mapper.UserMapper;
import com.campus.secondhand.security.LoginSessionService;
import com.campus.secondhand.service.UserService;
import com.campus.secondhand.util.RedisCacheService;
import com.campus.secondhand.vo.PageVo;
import com.campus.secondhand.vo.UserProfileVo;
import jakarta.annotation.Resource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class UserServiceImpl implements UserService {

    @Resource
    private UserMapper userMapper;

    @Resource
    private IdleItemMapper idleItemMapper;

    @Resource
    private OrderReviewMapper orderReviewMapper;

    @Resource
    private OrderMapper orderMapper;

    @Resource
    private PasswordEncoder passwordEncoder;

    @Resource
    private CampusAuthProperties campusAuthProperties;

    @Resource
    private LoginSessionService loginSessionService;

    @Resource
    private RedisCacheService redisCacheService;

    @Override
    public User getUser(Long id) {
        return userMapper.selectByPrimaryKey(id);
    }

    @Override
    public User userLogin(String identifier, String userPassword) {
        User user = userMapper.selectByLoginIdentifier(identifier.trim());
        if (user == null || user.getUserPassword() == null) {
            return null;
        }
        if (!passwordEncoder.matches(userPassword, user.getUserPassword())) {
            return null;
        }
        user.setUserPassword(null);
        return user;
    }

    @Override
    public User loginByCampusEmail(String campusEmail) {
        User user = userMapper.selectByCampusEmail(campusEmail.trim().toLowerCase());
        if (user != null) {
            user.setUserPassword(null);
        }
        return user;
    }

    @Override
    public boolean userSignIn(User userModel) {
        if (userMapper.selectByAccountNumber(userModel.getAccountNumber()) != null) {
            throw new BusinessException(ErrorMsg.ACCOUNT_EXIT, "该手机号已注册");
        }
        if (userModel.getStudentNo() != null && userMapper.selectByStudentNo(userModel.getStudentNo()) != null) {
            throw new BusinessException(ErrorMsg.ACCOUNT_EXIT, "该学号/工号已注册");
        }
        if (userModel.getCampusEmail() != null && userMapper.selectByCampusEmail(userModel.getCampusEmail()) != null) {
            throw new BusinessException(ErrorMsg.ACCOUNT_EXIT, "该校园邮箱已注册");
        }
        userModel.setUserPassword(passwordEncoder.encode(userModel.getUserPassword()));
        boolean inserted = userMapper.insert(userModel) == 1;
        userModel.setUserPassword(null);
        if (inserted) {
            redisCacheService.evictStatsUser();
        }
        return inserted;
    }

    @Override
    public boolean updateUserInfo(User userModel) {
        boolean ok = userMapper.updateByPrimaryKeySelective(userModel) == 1;
        if (ok && userModel.getId() != null) {
            redisCacheService.evictUserProfile(userModel.getId());
            redisCacheService.bumpIdleListVersion();
        }
        return ok;
    }

    @Override
    public boolean updatePassword(String newPassword, String oldPassword, Long id) {
        User user = userMapper.selectByIdWithPassword(id);
        if (user == null || user.getUserPassword() == null) {
            return false;
        }
        if (!passwordEncoder.matches(oldPassword, user.getUserPassword())) {
            return false;
        }
        return userMapper.updatePasswordById(passwordEncoder.encode(newPassword), id) == 1;
    }

    @Override
    public void assertCampusVerified(Long userId) {
        if (!campusAuthProperties.isRequireVerifyForTrade()) {
            return;
        }
        User user = userMapper.selectByPrimaryKey(userId);
        if (user == null || user.getAuthStatus() == null || user.getAuthStatus() != 2) {
            throw new BusinessException(ErrorMsg.CAMPUS_AUTH_REQUIRED);
        }
    }

    @Override
    public void assertCreditScoreForPublish(Long userId) {
        int minScore = campusAuthProperties.getMinCreditScoreForPublish();
        if (minScore <= 0) {
            return;
        }
        User user = userMapper.selectByPrimaryKey(userId);
        if (user == null) {
            throw new BusinessException(ErrorMsg.ACCOUNT_NOT_EXIT);
        }
        int currentScore = user.getCreditScore() != null ? user.getCreditScore() : 100;
        if (currentScore < minScore) {
            throw new BusinessException(
                    ErrorMsg.CREDIT_SCORE_TOO_LOW,
                    String.format("您当前的校园信用分为 %d 分，低于发布商品最低要求（%d 分），暂不可发布商品", currentScore, minScore)
            );
        }
    }

    @Override
    public PageVo<User> getVerifyList(Integer authStatus, int page, int nums) {
        List<User> list = userMapper.selectVerifyList(authStatus, (page - 1) * nums, nums);
        int count = userMapper.countVerifyList(authStatus);
        return new PageVo<>(list, count);
    }

    @Override
    public boolean auditCampusVerify(Long userId, Byte authStatus, String authRemark) {
        if (authStatus == null || (authStatus != 2 && authStatus != 3)) {
            throw new BusinessException(ErrorMsg.PARAM_ERROR, "审核状态仅支持通过(2)或驳回(3)");
        }
        User update = new User();
        update.setId(userId);
        update.setAuthStatus(authStatus);
        update.setAuthRemark(authRemark != null ? authRemark.trim() : "");
        boolean ok = userMapper.updateByPrimaryKeySelective(update) == 1;
        if (ok) {
            User latest = userMapper.selectByPrimaryKey(userId);
            if (latest != null) {
                loginSessionService.saveUser(latest);
            }
            redisCacheService.evictUserProfile(userId);
            redisCacheService.bumpIdleListVersion();
        }
        return ok;
    }

    @Override
    public void adjustCreditScore(Long userId, int delta) {
        if (userId == null || delta == 0) {
            return;
        }
        userMapper.adjustCreditScore(userId, delta);
        User latest = userMapper.selectByPrimaryKey(userId);
        if (latest != null && loginSessionService.getUser(userId) != null) {
            loginSessionService.saveUser(latest);
        }
        redisCacheService.evictUserProfile(userId);
    }

    @Override
    public UserProfileVo getUserProfile(Long userId) {
        return redisCacheService.getOrLoad(
                redisCacheService.userProfileKey(userId),
                UserProfileVo.class,
                300,
                480,
                () -> loadUserProfileFromDb(userId)
        );
    }

    private UserProfileVo loadUserProfileFromDb(Long userId) {
        User user = userMapper.selectByPrimaryKey(userId);
        if (user == null) {
            throw new BusinessException(ErrorMsg.ACCOUNT_NOT_EXIT);
        }
        // 公开主页脱敏敏感隐私字段
        User publicUser = new User();
        publicUser.setId(user.getId());
        publicUser.setNickname(user.getNickname());
        publicUser.setAvatar(user.getAvatar());
        publicUser.setSignInTime(user.getSignInTime());
        publicUser.setCollege(user.getCollege());
        publicUser.setAuthStatus(user.getAuthStatus());
        publicUser.setCreditScore(user.getCreditScore() != null ? user.getCreditScore() : 100);

        List<IdleItem> onlineItems = idleItemMapper.selectOnlineByUserId(userId);
        for (IdleItem item : onlineItems) {
            item.setUser(publicUser);
        }

        List<OrderReview> reviews = orderReviewMapper.selectByRevieweeId(userId);
        if (!reviews.isEmpty()) {
            Set<Long> reviewerIds = new HashSet<>();
            Set<Long> idleIds = new HashSet<>();
            for (OrderReview r : reviews) {
                reviewerIds.add(r.getReviewerId());
                if (r.getIdleId() != null) idleIds.add(r.getIdleId());
            }
            Map<Long, User> userMap = new HashMap<>();
            if (!reviewerIds.isEmpty()) {
                for (User u : userMapper.findUserByList(new ArrayList<>(reviewerIds))) {
                    userMap.put(u.getId(), u);
                }
            }
            Map<Long, IdleItem> idleMap = new HashMap<>();
            if (!idleIds.isEmpty()) {
                for (IdleItem it : idleItemMapper.findIdleByList(new ArrayList<>(idleIds))) {
                    idleMap.put(it.getId(), it);
                }
            }
            for (OrderReview r : reviews) {
                r.setReviewer(userMap.get(r.getReviewerId()));
                r.setIdleItem(idleMap.get(r.getIdleId()));
            }
        }

        int goodRate = 100;
        if (!reviews.isEmpty()) {
            long goodCount = reviews.stream().filter(r -> r.getRating() != null && r.getRating() >= 4).count();
            goodRate = (int) Math.round(goodCount * 100.0 / reviews.size());
        }

        int soldCount = orderMapper.countCompletedBySeller(userId);
        int boughtCount = orderMapper.countCompletedByBuyer(userId);
        List<Order> soldOrders = orderMapper.findCompletedSoldOrdersBySeller(userId, 20);
        if (!soldOrders.isEmpty()) {
            Set<Long> soldIdleIds = new LinkedHashSet<>();
            for (Order so : soldOrders) {
                if (so.getIdleId() != null) soldIdleIds.add(so.getIdleId());
            }
            Map<Long, IdleItem> soldIdleMap = new HashMap<>();
            if (!soldIdleIds.isEmpty()) {
                for (IdleItem it : idleItemMapper.findIdleByList(new ArrayList<>(soldIdleIds))) {
                    soldIdleMap.put(it.getId(), it);
                }
            }
            for (Order so : soldOrders) {
                so.setIdleItem(soldIdleMap.get(so.getIdleId()));
            }
        }

        return UserProfileVo.builder()
                .user(publicUser)
                .creditLevel(resolveCreditLevel(publicUser.getCreditScore()))
                .goodRate(goodRate)
                .soldCount(soldCount)
                .boughtCount(boughtCount)
                .totalDealCount(soldCount + boughtCount)
                .onlineItems(onlineItems)
                .soldOrders(soldOrders)
                .reviews(reviews)
                .build();
    }

    public static String resolveCreditLevel(Integer score) {
        int s = score == null ? 100 : score;
        if (s >= 110) return "信用极好";
        if (s >= 95) return "信用优秀";
        if (s >= 80) return "信用良好";
        if (s >= 60) return "信用一般";
        return "信用较低";
    }

    @Override
    public PageVo<User> getUserByStatus(int status, int page, int nums) {
        List<User> list;
        int count;
        if (status == 0) {
            count = userMapper.countNormalUser();
            list = userMapper.getNormalUser((page - 1) * nums, nums);
        } else {
            count = userMapper.countBanUser();
            list = userMapper.getBanUser((page - 1) * nums, nums);
        }
        return new PageVo<>(list, count);
    }

    @Override
    public Long getUserId(String nickname) {
        return userMapper.selectByUserName(nickname);
    }

    @Override
    public PageVo<User> getUserByNumber(String searchValue, int mode) {
        List<User> list = userMapper.getUserByNumber(searchValue, mode - 1);
        return new PageVo<>(list, list.size());
    }

    @Override
    public int getTotalUserCount() {
        return userMapper.countTotalUser();
    }

    @Override
    public int getNewUserCount() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        Date startDate = calendar.getTime();
        calendar.add(Calendar.MONTH, 1);
        Date endDate = calendar.getTime();
        return userMapper.countUsersByDateRange(startDate, endDate);
    }

    @Override
    public int getActiveUserCount() {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_MONTH, -30);
        return userMapper.countActiveUsers(calendar.getTime());
    }
}
