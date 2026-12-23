package com.campus.secondhand.controller;

import com.campus.secondhand.common.enums.ErrorMsg;
import com.campus.secondhand.converter.IdleItemConverter;
import com.campus.secondhand.dto.*;
import com.campus.secondhand.entity.IdleItem;
import com.campus.secondhand.exception.BusinessException;
import com.campus.secondhand.security.LoginUser;
import com.campus.secondhand.security.SecurityUtils;
import com.campus.secondhand.service.BrowseHistoryService;
import com.campus.secondhand.service.IdleItemService;
import com.campus.secondhand.service.UserService;
import com.campus.secondhand.util.DeepSeekImageClassifier;
import com.campus.secondhand.util.SensitiveWordFilter;
import com.campus.secondhand.vo.ResultVo;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 闲置商品发布、图像识别辅助分类、草稿箱、编辑与多维检索接口
 */
@RestController
@RequestMapping("idle")
@RequiredArgsConstructor
public class IdleItemController {

    private final IdleItemService idleItemService;
    private final UserService userService;
    private final BrowseHistoryService browseHistoryService;
    private final SensitiveWordFilter sensitiveWordFilter;
    private final DeepSeekImageClassifier deepSeekImageClassifier;

    /**
     * 发布闲置或保存草稿（发布态强制校验校园实名认证、信用分门槛与敏感词初审）
     */
    @PostMapping("add")
    public ResultVo<?> addIdleItem(@Valid @RequestBody IdleItemCreateDTO dto) {
        Long userId = SecurityUtils.getCurrentUserId();
        IdleItem item = IdleItemConverter.toEntity(dto, userId);
        if (item.getIdleStatus() == 1) {
            userService.assertCampusVerified(userId);
            userService.assertCreditScoreForPublish(userId);
            checkSensitiveWords(item.getIdleName(), item.getIdleDetails());
        }
        if (idleItemService.addIdleItem(item)) {
            return ResultVo.success(item);
        }
        return ResultVo.fail(ErrorMsg.SYSTEM_ERROR);
    }

    /**
     * 毕业生批量发布闲置（统一校验实名认证、信用分门槛与敏感词初审）
     */
    @PostMapping("batch-add")
    public ResultVo<?> batchAddIdleItems(@Valid @RequestBody BatchIdleCreateDTO dto) {
        Long userId = SecurityUtils.getCurrentUserId();
        userService.assertCampusVerified(userId);
        userService.assertCreditScoreForPublish(userId);

        List<IdleItem> created = new ArrayList<>();
        for (IdleItemCreateDTO itemDto : dto.getItems()) {
            IdleItem item = IdleItemConverter.toEntity(itemDto, userId);
            if (item.getIdleStatus() == 1) {
                checkSensitiveWords(item.getIdleName(), item.getIdleDetails());
            }
            if (idleItemService.addIdleItem(item)) {
                created.add(item);
            }
        }
        return ResultVo.success(created);
    }

    /**
     * 上传图片后调用 DeepSeek Flash 自动识别推荐校园分类与成色
     */
    @PostMapping("classify-image")
    public ResultVo<?> classifyImage(@Valid @RequestBody ImageClassifyDTO dto) {
        return ResultVo.success(deepSeekImageClassifier.classifyByImageUrl(dto.getImageUrl(), dto.getHintText()));
    }

    /**
     * 获取商品详情（已登录用户自动记录浏览历史）
     */
    @GetMapping("info")
    public ResultVo<?> getIdleItem(@RequestParam("id") Long id) {
        IdleItem item = idleItemService.getIdleItem(id);
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (item != null && currentUserId != null) {
            browseHistoryService.recordView(currentUserId, id);
        }
        return ResultVo.success(item);
    }

    @GetMapping("all")
    public ResultVo<?> getAllIdleItem() {
        Long userId = SecurityUtils.getCurrentUserId();
        return ResultVo.success(idleItemService.getAllIdelItem(userId));
    }

    /**
     * 多维组合检索：关键词 + 分类 + 价格区间 + 成色 + 发布时间 + 排序
     * 普通登录用户浏览集市时自动过滤掉自己发布的商品
     */
    @GetMapping("find")
    public ResultVo<?> findIdleItem(IdleItemQueryDTO queryDTO) {
        applyExcludeSelf(queryDTO);
        return ResultVo.success(idleItemService.searchIdleItems(queryDTO));
    }

    @GetMapping("lable")
    public ResultVo<?> findIdleItemByLable(IdleItemQueryDTO queryDTO) {
        if (queryDTO.getIdleLabel() == null) {
            return ResultVo.fail(ErrorMsg.MISSING_PARAMETER);
        }
        applyExcludeSelf(queryDTO);
        return ResultVo.success(idleItemService.searchIdleItems(queryDTO));
    }

    private void applyExcludeSelf(IdleItemQueryDTO queryDTO) {
        LoginUser loginUser = SecurityUtils.getCurrentLoginUser();
        if (loginUser != null && !loginUser.isAdmin()) {
            queryDTO.setExcludeUserId(loginUser.getId());
        } else {
            queryDTO.setExcludeUserId(null);
        }
    }

    /**
     * 编辑商品信息、草稿转发布、上下架与删除
     */
    @PostMapping("update")
    public ResultVo<?> updateIdleItem(@Valid @RequestBody IdleItemUpdateDTO dto) {
        Long userId = SecurityUtils.getCurrentUserId();
        IdleItem existing = idleItemService.getIdleItem(dto.getId());
        if (existing == null) {
            return ResultVo.fail(ErrorMsg.PARAM_ERROR, "商品不存在");
        }
        if (!existing.getUserId().equals(userId)) {
            return ResultVo.fail(ErrorMsg.FORBIDDEN);
        }
        if (existing.getIdleStatus() != null && existing.getIdleStatus() == 4) {
            return ResultVo.fail(ErrorMsg.ORDER_STATUS_ERROR, "商品已接单锁定交易中，请在订单页处理后再操作");
        }
        if (existing.getIdleStatus() != null && existing.getIdleStatus() == 5
                && dto.getIdleStatus() != null && dto.getIdleStatus() == 1) {
            return ResultVo.fail(ErrorMsg.ORDER_STATUS_ERROR, "已售出商品不可重新上架");
        }

        IdleItem item = IdleItemConverter.toEntity(dto, userId);
        byte nextStatus = item.getIdleStatus() != null ? item.getIdleStatus() : existing.getIdleStatus();
        if (nextStatus == 1) {
            userService.assertCampusVerified(userId);
            userService.assertCreditScoreForPublish(userId);
            String title = item.getIdleName() != null ? item.getIdleName() : existing.getIdleName();
            String details = item.getIdleDetails() != null ? item.getIdleDetails() : existing.getIdleDetails();
            checkSensitiveWords(title, details);
            if (existing.getIdleStatus() != null && existing.getIdleStatus() == 3) {
                item.setReleaseTime(new Date());
            }
        }
        if (idleItemService.updateIdleItem(item)) {
            return ResultVo.success();
        }
        return ResultVo.fail(ErrorMsg.SYSTEM_ERROR);
    }

    private void checkSensitiveWords(String title, String details) {
        String combined = (title == null ? "" : title) + " " + (details == null ? "" : details);
        List<String> hits = sensitiveWordFilter.findSensitiveWords(combined);
        if (!hits.isEmpty()) {
            throw new BusinessException(ErrorMsg.SENSITIVE_WORD_HIT,
                    "商品内容包含违规敏感词：" + String.join("、", hits) + "，请修改后再发布");
        }
    }
}
