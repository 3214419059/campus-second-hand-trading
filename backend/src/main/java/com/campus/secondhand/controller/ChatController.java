package com.campus.secondhand.controller;

import com.campus.secondhand.dto.ChatBargainRespondDTO;
import com.campus.secondhand.dto.ChatSendDTO;
import com.campus.secondhand.security.SecurityUtils;
import com.campus.secondhand.service.ChatService;
import com.campus.secondhand.vo.ResultVo;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 站内 IM 即时聊天 REST 辅助接口（配合 /ws/chat WebSocket 实时推送与议价响应）
 */
@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @PostMapping("/send")
    public ResultVo<?> sendMessage(@Valid @RequestBody ChatSendDTO dto) {
        Long userId = SecurityUtils.getCurrentUserId();
        return ResultVo.success(chatService.sendMessage(userId, dto));
    }

    @PostMapping("/bargain/respond")
    public ResultVo<?> respondBargain(@Valid @RequestBody ChatBargainRespondDTO dto) {
        Long userId = SecurityUtils.getCurrentUserId();
        return ResultVo.success(chatService.respondBargain(userId, dto));
    }

    @GetMapping("/sessions")
    public ResultVo<?> getSessions() {
        Long userId = SecurityUtils.getCurrentUserId();
        return ResultVo.success(chatService.getSessions(userId));
    }

    @GetMapping("/messages")
    public ResultVo<?> getMessages(@RequestParam("peerId") Long peerId) {
        Long userId = SecurityUtils.getCurrentUserId();
        return ResultVo.success(chatService.getConversation(userId, peerId));
    }

    @GetMapping("/unread-count")
    public ResultVo<?> getUnreadCount() {
        Long userId = SecurityUtils.getCurrentUserId();
        return ResultVo.success(chatService.getUnreadCount(userId));
    }
}
