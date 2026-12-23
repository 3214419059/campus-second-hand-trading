package com.campus.secondhand.controller;

import com.campus.secondhand.common.enums.ErrorMsg;
import com.campus.secondhand.converter.MessageConverter;
import com.campus.secondhand.dto.MessageSendDTO;
import com.campus.secondhand.entity.IdleItem;
import com.campus.secondhand.entity.Message;
import com.campus.secondhand.entity.Notification;
import com.campus.secondhand.exception.BusinessException;
import com.campus.secondhand.security.SecurityUtils;
import com.campus.secondhand.service.IdleItemService;
import com.campus.secondhand.service.MessageService;
import com.campus.secondhand.service.NotificationService;
import com.campus.secondhand.util.SensitiveWordFilter;
import com.campus.secondhand.vo.ResultVo;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品公开留言接口（含敏感词校验与新咨询实时提醒推送）
 */
@RestController
@RequestMapping("/message")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;
    private final IdleItemService idleItemService;
    private final NotificationService notificationService;
    private final SensitiveWordFilter sensitiveWordFilter;

    @PostMapping("/send")
    public ResultVo<?> sendMessage(@Valid @RequestBody MessageSendDTO dto) {
        List<String> hits = sensitiveWordFilter.findSensitiveWords(dto.getContent());
        if (!hits.isEmpty()) {
            throw new BusinessException(ErrorMsg.SENSITIVE_WORD_HIT,
                    "留言包含违规敏感词：" + String.join("、", hits));
        }
        Long userId = SecurityUtils.getCurrentUserId();
        Message message = MessageConverter.toEntity(dto, userId);
        if (messageService.addMessage(message)) {
            Long receiverId = dto.getToUser();
            IdleItem item = dto.getIdleId() != null ? idleItemService.getIdleItem(dto.getIdleId()) : null;
            if (receiverId == null && item != null) {
                receiverId = item.getUserId();
            }
            if (receiverId != null && !receiverId.equals(userId)) {
                String plain = dto.getContent().replaceAll("<[^>]+>", " ").trim();
                if (plain.length() > 60) {
                    plain = plain.substring(0, 60) + "...";
                }
                String title = item != null ? ("收到新咨询：《" + item.getIdleName() + "》") : "收到新的商品咨询留言";
                notificationService.notify(
                        receiverId,
                        Notification.TYPE_CONSULT,
                        title,
                        plain,
                        dto.getIdleId(),
                        "/details?id=" + dto.getIdleId()
                );
            }
            return ResultVo.success(message);
        }
        return ResultVo.fail(ErrorMsg.SYSTEM_ERROR);
    }

    @GetMapping("/info")
    public ResultVo<?> getMessage(@RequestParam("id") Long id) {
        return ResultVo.success(messageService.getMessage(id));
    }

    @GetMapping("/idle")
    public ResultVo<?> getAllIdleMessage(@RequestParam("idleId") Long idleId) {
        return ResultVo.success(messageService.getAllIdleMessage(idleId));
    }

    @GetMapping("/my")
    public ResultVo<?> getAllMyMessage() {
        Long userId = SecurityUtils.getCurrentUserId();
        return ResultVo.success(messageService.getAllMyMessage(userId));
    }

    @GetMapping("/delete")
    public ResultVo<?> deleteMessage(@RequestParam("id") Long id) {
        if (messageService.deleteMessage(id)) {
            return ResultVo.success();
        }
        return ResultVo.fail(ErrorMsg.SYSTEM_ERROR);
    }
}
