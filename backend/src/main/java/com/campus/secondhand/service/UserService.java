package com.campus.secondhand.service;

import com.campus.secondhand.entity.User;
import com.campus.secondhand.vo.PageVo;
import com.campus.secondhand.vo.UserProfileVo;

public interface UserService {

    User getUser(Long id);

    /**
     * 密码登录（支持手机号 / 学号 / 校园邮箱）
     */
    User userLogin(String identifier, String userPassword);

    /**
     * 校园邮箱验证码登录
     */
    User loginByCampusEmail(String campusEmail);

    boolean userSignIn(User userModel);

    boolean updateUserInfo(User userModel);

    boolean updatePassword(String newPassword, String oldPassword, Long id);

    /**
     * 校验校园身份是否已认证通过（若开启交易实名准入，未认证抛出 BusinessException）
     */
    void assertCampusVerified(Long userId);

    /**
     * 校验用户信用分是否满足发布商品的最低门槛（默认 >= 60 分，不足则抛出 BusinessException）
     */
    void assertCreditScoreForPublish(Long userId);

    /**
     * 获取校园实名认证审核分页列表
     */
    PageVo<User> getVerifyList(Integer authStatus, int page, int nums);

    /**
     * 管理员审核校园实名认证
     */
    boolean auditCampusVerify(Long userId, Byte authStatus, String authRemark);

    /**
     * 调整用户信用分（自动限制在 0 ~ 120）
     */
    void adjustCreditScore(Long userId, int delta);

    /**
     * 获取用户公开个人主页（脱敏资料、信用等级、在售商品、历史收到的评价）
     */
    UserProfileVo getUserProfile(Long userId);

    PageVo<User> getUserByStatus(int status, int page, int nums);

    Long getUserId(String nickname);

    PageVo<User> getUserByNumber(String searchValue, int mode);

    int getTotalUserCount();

    int getNewUserCount();

    int getActiveUserCount();
}
