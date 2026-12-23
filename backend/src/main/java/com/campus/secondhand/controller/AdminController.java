package com.campus.secondhand.controller;

import com.campus.secondhand.common.enums.ErrorMsg;
import com.campus.secondhand.converter.AdminConverter;
import com.campus.secondhand.dto.*;
import com.campus.secondhand.entity.Admin;
import com.campus.secondhand.entity.IdleItem;
import com.campus.secondhand.entity.User;
import com.campus.secondhand.security.ChatSessionManager;
import com.campus.secondhand.security.JwtUtil;
import com.campus.secondhand.security.LoginSessionService;
import com.campus.secondhand.security.LoginUser;
import com.campus.secondhand.security.SecurityUtils;
import com.campus.secondhand.security.TokenBlacklistService;
import com.campus.secondhand.service.AdminService;
import com.campus.secondhand.service.IdleItemService;
import com.campus.secondhand.service.OrderService;
import com.campus.secondhand.service.ReportService;
import com.campus.secondhand.service.UserService;
import com.campus.secondhand.vo.AdminLoginVo;
import com.campus.secondhand.vo.ResultVo;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 后台管理员接口（除登录外均由 Spring Security 统一校验 ROLE_ADMIN）
 */
@RestController
@RequestMapping("admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final IdleItemService idleItemService;
    private final OrderService orderService;
    private final UserService userService;
    private final ReportService reportService;
    private final JwtUtil jwtUtil;
    private final TokenBlacklistService tokenBlacklistService;
    private final LoginSessionService loginSessionService;
    private final ChatSessionManager chatSessionManager;

    @PostMapping("login")
    public ResultVo<?> login(@Valid @RequestBody AdminLoginDTO dto) {
        Admin admin = adminService.login(dto.getAccountNumber(), dto.getAdminPassword());
        if (admin == null) {
            return ResultVo.fail(ErrorMsg.EMAIL_LOGIN_ERROR);
        }
        String token = jwtUtil.generateToken(admin.getId(), admin.getAdminName(), LoginUser.ROLE_ADMIN);
        loginSessionService.saveAdmin(admin);
        return ResultVo.success(new AdminLoginVo(token, admin));
    }

    @PostMapping("loginOut")
    public ResultVo<?> loginOut() {
        LoginUser loginUser = SecurityUtils.getCurrentLoginUser();
        if (loginUser != null) {
            tokenBlacklistService.blacklist(loginUser);
            loginSessionService.removeAdmin(loginUser.getId());
        }
        return ResultVo.success();
    }

    @GetMapping("info")
    public ResultVo<?> getAdminInfo() {
        Long adminId = SecurityUtils.getCurrentUserId();
        Admin cached = loginSessionService.getAdmin(adminId);
        if (cached != null) {
            return ResultVo.success(cached);
        }
        Admin admin = adminService.getAdminById(adminId);
        if (admin != null) {
            loginSessionService.saveAdmin(admin);
        }
        return ResultVo.success(admin);
    }

    @GetMapping("list")
    public ResultVo<?> getAdminList(PageQueryDTO queryDTO) {
        return ResultVo.success(adminService.getAdminList(queryDTO.getSafePage(), queryDTO.getSafeNums()));
    }

    @PostMapping("add")
    public ResultVo<?> addAdmin(@Valid @RequestBody AdminCreateDTO dto) {
        Admin admin = AdminConverter.toEntity(dto);
        if (adminService.addAdmin(admin)) {
            return ResultVo.success();
        }
        return ResultVo.fail(ErrorMsg.PARAM_ERROR);
    }

    @GetMapping("idleList")
    public ResultVo<?> idleList(AdminIdleQueryDTO queryDTO) {
        if (queryDTO.getStatus() == null) {
            return ResultVo.fail(ErrorMsg.MISSING_PARAMETER);
        }
        return ResultVo.success(idleItemService.adminGetIdleList(
                queryDTO.getStatus(), queryDTO.getSafePage(), queryDTO.getSafeNums()));
    }

    @GetMapping("updateIdleStatus")
    public ResultVo<?> updateIdleStatus(@RequestParam("id") @NotNull Long id,
                                        @RequestParam("status") @NotNull Integer status) {
        IdleItem idleItem = new IdleItem();
        idleItem.setId(id);
        idleItem.setIdleStatus(status.byteValue());
        if (idleItemService.updateIdleItem(idleItem)) {
            return ResultVo.success();
        }
        return ResultVo.fail(ErrorMsg.SYSTEM_ERROR);
    }

    @GetMapping("orderList")
    public ResultVo<?> orderList(PageQueryDTO queryDTO) {
        return ResultVo.success(orderService.getAllOrder(queryDTO.getSafePage(), queryDTO.getSafeNums()));
    }

    @GetMapping("deleteOrder")
    public ResultVo<?> deleteOrder(@RequestParam("id") @NotNull Long id) {
        if (orderService.deleteOrder(id)) {
            return ResultVo.success();
        }
        return ResultVo.fail(ErrorMsg.SYSTEM_ERROR);
    }

    @GetMapping("userList")
    public ResultVo<?> userList(AdminUserQueryDTO queryDTO) {
        if (queryDTO.getStatus() == null) {
            return ResultVo.fail(ErrorMsg.MISSING_PARAMETER);
        }
        return ResultVo.success(userService.getUserByStatus(
                queryDTO.getStatus(), queryDTO.getSafePage(), queryDTO.getSafeNums()));
    }

    @GetMapping("updateUserStatus")
    public ResultVo<?> updateUserStatus(@RequestParam("id") @NotNull Long id,
                                        @RequestParam("status") @NotNull Integer status) {
        User user = new User();
        user.setId(id);
        user.setUserStatus(status.byteValue());
        if (userService.updateUserInfo(user)) {
            if (status == 1) {
                // 封号立即生效：全部活跃 Token 写入 Redis 黑名单 + 清除登录缓存 + WebSocket 实时踢下线
                tokenBlacklistService.blacklistAllUserTokens(id);
                loginSessionService.removeUser(id);
                chatSessionManager.kickUser(id, "您的账号已被管理员封禁，已强制下线");
            } else if (status == 0) {
                // 解封仅清除封禁提示标记，已被拉黑的历史 Token 仍不可复用，需重新登录
                tokenBlacklistService.clearUserBannedFlag(id);
            }
            return ResultVo.success();
        }
        return ResultVo.fail(ErrorMsg.SYSTEM_ERROR);
    }

    @GetMapping("queryIdle")
    public ResultVo<?> queryIdle(AdminIdleQueryDTO queryDTO) {
        if (queryDTO.getStatus() == null) {
            return ResultVo.fail(ErrorMsg.MISSING_PARAMETER);
        }
        String findValue = queryDTO.getFindValue() == null ? "" : queryDTO.getFindValue();
        int p = queryDTO.getSafePage();
        int n = queryDTO.getSafeNums();
        if (queryDTO.getStatus() == 1) {
            return ResultVo.success(idleItemService.findIdleItem(findValue, p, n));
        }
        return ResultVo.success(idleItemService.findIdleItem1(findValue, queryDTO.getStatus(), p, n));
    }

    @GetMapping("queryOrder")
    public ResultVo<?> queryOrder(AdminOrderQueryDTO queryDTO) {
        int p = queryDTO.getSafePage();
        int n = queryDTO.getSafeNums();
        String searchValue = queryDTO.getSearchValue();
        if (searchValue == null || searchValue.isEmpty()) {
            return ResultVo.success(orderService.getAllOrder(p, n));
        }
        return ResultVo.success(orderService.findOrderByNumber(searchValue, p, n));
    }

    @GetMapping("queryUser")
    public ResultVo<?> queryUser(AdminUserQueryDTO queryDTO) {
        int p = queryDTO.getSafePage();
        int n = queryDTO.getSafeNums();
        String searchValue = queryDTO.getSearchValue();
        Integer mode = queryDTO.getMode();
        if (mode != null && mode == 1) {
            if (searchValue == null || searchValue.isEmpty()) {
                return ResultVo.success(userService.getUserByStatus(0, p, n));
            }
            return ResultVo.success(userService.getUserByNumber(searchValue, mode));
        } else if (mode != null && mode == 2) {
            if (searchValue == null || searchValue.isEmpty()) {
                return ResultVo.success(userService.getUserByStatus(1, p, n));
            }
            return ResultVo.success(userService.getUserByNumber(searchValue, mode));
        }
        return ResultVo.success(adminService.getAdminList(p, n));
    }

    /**
     * 校园实名认证审核列表
     */
    @GetMapping("verifyList")
    public ResultVo<?> verifyList(@RequestParam(value = "authStatus", required = false) Integer authStatus,
                                  PageQueryDTO queryDTO) {
        return ResultVo.success(userService.getVerifyList(authStatus, queryDTO.getSafePage(), queryDTO.getSafeNums()));
    }

    /**
     * 审核校园实名认证申请（通过/驳回）
     */
    @PostMapping("auditVerify")
    public ResultVo<?> auditVerify(@Valid @RequestBody CampusVerifyAuditDTO dto) {
        if (userService.auditCampusVerify(dto.getUserId(), dto.getAuthStatus(), dto.getAuthRemark())) {
            return ResultVo.success();
        }
        return ResultVo.fail(ErrorMsg.SYSTEM_ERROR);
    }

    /**
     * 用户举报审核列表
     */
    @GetMapping("reportList")
    public ResultVo<?> reportList(@RequestParam(value = "status", required = false) Integer status,
                                  PageQueryDTO queryDTO) {
        return ResultVo.success(reportService.getAdminReportList(status, queryDTO.getSafePage(), queryDTO.getSafeNums()));
    }

    /**
     * 处理用户举报（举报成立自动违规下架商品并扣除卖家信用分 / 驳回举报）
     */
    @PostMapping("handleReport")
    public ResultVo<?> handleReport(@Valid @RequestBody ReportHandleDTO dto) {
        Long adminId = SecurityUtils.getCurrentUserId();
        if (reportService.handleReport(adminId, dto)) {
            return ResultVo.success();
        }
        return ResultVo.fail(ErrorMsg.SYSTEM_ERROR);
    }
}
