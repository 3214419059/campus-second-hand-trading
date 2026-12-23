package com.campus.secondhand.controller;

import com.campus.secondhand.common.enums.ErrorMsg;
import com.campus.secondhand.converter.UserConverter;
import com.campus.secondhand.dto.*;
import com.campus.secondhand.entity.User;
import com.campus.secondhand.exception.BusinessException;
import com.campus.secondhand.security.*;
import com.campus.secondhand.service.UserService;
import com.campus.secondhand.vo.ResultVo;
import com.campus.secondhand.vo.UserLoginVo;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 校园用户认证、实名审核申请与个人主页接口
 */
@RestController
@RequestMapping("user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final JwtUtil jwtUtil;
    private final TokenBlacklistService tokenBlacklistService;
    private final LoginSessionService loginSessionService;
    private final VerifyCodeService verifyCodeService;

    /**
     * 发送校园邮箱验证码（写入 Redis 5 分钟有效）
     */
    @PostMapping("send-code")
    public ResultVo<?> sendCode(@Valid @RequestBody SendVerifyCodeDTO dto) {
        String devCode = verifyCodeService.sendCode(dto.getScene(), dto.getCampusEmail());
        Map<String, Object> data = new HashMap<>();
        data.put("message", devCode == null ? "验证码已发送至校园邮箱，5分钟内有效" : "开发模式模拟发送成功，5分钟内有效");
        if (devCode != null) {
            data.put("devCode", devCode);
        }
        return ResultVo.success(data);
    }

    /**
     * 校园用户注册（手机号 + 学号/工号 + 校园邮箱 + 邮箱验证码 + BCrypt 密码加密）
     */
    @PostMapping("sign-in")
    public ResultVo<?> signIn(@Valid @RequestBody UserRegisterDTO dto) {
        verifyCodeService.validateCampusEmail(dto.getCampusEmail());
        if (!verifyCodeService.verifyAndConsume("register", dto.getCampusEmail(), dto.getVerifyCode())) {
            throw new BusinessException(ErrorMsg.VERIFY_CODE_ERROR);
        }
        User user = UserConverter.toEntity(dto);
        if (userService.userSignIn(user)) {
            return ResultVo.success(user);
        }
        return ResultVo.fail(ErrorMsg.REGISTER_ERROR);
    }

    /**
     * 用户登录：支持密码登录（手机号/学号/校园邮箱）与校园邮箱验证码登录
     */
    @PostMapping("login")
    public ResultVo<?> login(@Valid @RequestBody UserLoginDTO dto) {
        User user;
        if ("CODE".equalsIgnoreCase(dto.getLoginType())) {
            verifyCodeService.validateCampusEmail(dto.getAccountNumber());
            if (!verifyCodeService.verifyAndConsume("login", dto.getAccountNumber(), dto.getVerifyCode())) {
                return ResultVo.fail(ErrorMsg.VERIFY_CODE_ERROR);
            }
            user = userService.loginByCampusEmail(dto.getAccountNumber());
            if (user == null) {
                return ResultVo.fail(ErrorMsg.ACCOUNT_NOT_EXIT);
            }
        } else {
            if (!StringUtils.hasText(dto.getUserPassword())) {
                return ResultVo.fail(ErrorMsg.PARAM_ERROR, "密码不能为空");
            }
            user = userService.userLogin(dto.getAccountNumber(), dto.getUserPassword());
            if (user == null) {
                return ResultVo.fail(ErrorMsg.EMAIL_LOGIN_ERROR);
            }
        }

        if (user.getUserStatus() != null && user.getUserStatus().equals((byte) 1)) {
            return ResultVo.fail(ErrorMsg.ACCOUNT_Ban);
        }
        tokenBlacklistService.clearUserBannedFlag(user.getId());
        String token = jwtUtil.generateToken(user.getId(), user.getNickname(), LoginUser.ROLE_USER);
        tokenBlacklistService.registerActiveToken(jwtUtil.parseToken(token));
        loginSessionService.saveUser(user);
        return ResultVo.success(new UserLoginVo(token, user));
    }

    /**
     * 退出登录：将当前 Token 加入 Redis 黑名单，并删除 Redis 中的用户身份缓存
     */
    @PostMapping("logout")
    public ResultVo<?> logout() {
        LoginUser loginUser = SecurityUtils.getCurrentLoginUser();
        if (loginUser != null) {
            tokenBlacklistService.blacklist(loginUser);
            loginSessionService.removeUser(loginUser.getId());
        }
        return ResultVo.success();
    }

    /**
     * 获取当前登录用户信息（优先从 Redis 缓存读取，未命中则回源数据库并回填）
     */
    @GetMapping("info")
    public ResultVo<?> getOneUser() {
        Long userId = SecurityUtils.getCurrentUserId();
        User cached = loginSessionService.getUser(userId);
        if (cached != null) {
            return ResultVo.success(cached);
        }
        User user = userService.getUser(userId);
        if (user != null) {
            loginSessionService.saveUser(user);
        }
        return ResultVo.success(user);
    }

    /**
     * 获取公开个人主页（头像、认证状态、信用分与信用等级、在售商品、历史评价）
     */
    @GetMapping("profile")
    public ResultVo<?> getPublicProfile(@RequestParam("userId") Long userId) {
        return ResultVo.success(userService.getUserProfile(userId));
    }

    /**
     * 提交校园身份实名认证申请（校园卡 OSS 图 + 真实姓名 + 学号/工号 + 院系）
     */
    @PostMapping("campus-verify")
    public ResultVo<?> submitCampusVerify(@Valid @RequestBody CampusVerifySubmitDTO dto) {
        Long userId = SecurityUtils.getCurrentUserId();
        User update = UserConverter.toVerifyEntity(dto, userId);
        if (userService.updateUserInfo(update)) {
            User latest = userService.getUser(userId);
            if (latest != null) {
                loginSessionService.saveUser(latest);
            }
            return ResultVo.success(latest);
        }
        return ResultVo.fail(ErrorMsg.SYSTEM_ERROR);
    }

    /**
     * 修改用户公开资料（仅昵称/头像），成功后同步刷新 Redis 缓存
     */
    @PostMapping("info")
    public ResultVo<?> updateUserPublicInfo(@Valid @RequestBody UserProfileUpdateDTO dto) {
        Long userId = SecurityUtils.getCurrentUserId();
        User user = UserConverter.toEntity(dto, userId);
        if (userService.updateUserInfo(user)) {
            User latest = userService.getUser(userId);
            if (latest != null) {
                loginSessionService.saveUser(latest);
            }
            return ResultVo.success();
        }
        return ResultVo.fail(ErrorMsg.SYSTEM_ERROR);
    }

    /**
     * 修改密码：BCrypt 校验原密码并更新，成功后将当前 Token 加入黑名单并清理 Redis 登录信息
     */
    @PostMapping("password")
    public ResultVo<?> updateUserPassword(@Valid @RequestBody PasswordUpdateDTO dto) {
        LoginUser loginUser = SecurityUtils.getCurrentLoginUser();
        if (loginUser == null) {
            return ResultVo.fail(ErrorMsg.TOKEN_INVALID);
        }
        if (userService.updatePassword(dto.getNewPassword(), dto.getOldPassword(), loginUser.getId())) {
            tokenBlacklistService.blacklist(loginUser);
            loginSessionService.removeUser(loginUser.getId());
            return ResultVo.success();
        }
        return ResultVo.fail(ErrorMsg.PASSWORD_RESET_ERROR);
    }
}
