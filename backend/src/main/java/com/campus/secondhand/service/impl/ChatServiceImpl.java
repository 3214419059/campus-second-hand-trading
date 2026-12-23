package com.campus.secondhand.service.impl;

import com.campus.secondhand.common.enums.ErrorMsg;
import com.campus.secondhand.dto.ChatBargainRespondDTO;
import com.campus.secondhand.dto.ChatSendDTO;
import com.campus.secondhand.entity.ChatMessage;
import com.campus.secondhand.entity.IdleItem;
import com.campus.secondhand.entity.Notification;
import com.campus.secondhand.entity.User;
import com.campus.secondhand.exception.BusinessException;
import com.campus.secondhand.mapper.ChatMessageMapper;
import com.campus.secondhand.mapper.IdleItemMapper;
import com.campus.secondhand.mapper.UserMapper;
import com.campus.secondhand.security.ChatSessionManager;
import com.campus.secondhand.service.ChatService;
import com.campus.secondhand.service.NotificationService;
import com.campus.secondhand.util.SensitiveWordFilter;
import com.campus.secondhand.vo.ChatSessionVo;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.*;

@Service
public class ChatServiceImpl implements ChatService {

    @Resource
    private ChatMessageMapper chatMessageMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private IdleItemMapper idleItemMapper;

    @Resource
    private SensitiveWordFilter sensitiveWordFilter;

    @Resource
    private ChatSessionManager chatSessionManager;

    @Resource
    private NotificationService notificationService;

    @Resource
    private ObjectMapper objectMapper;

    @Override
    public ChatMessage sendMessage(Long senderId, ChatSendDTO dto) {
        if (senderId.equals(dto.getReceiverId())) {
            throw new BusinessException(ErrorMsg.CHAT_ERROR, "不能给自己发送私信");
        }
        String content = dto.getContent().trim();
        byte msgType = dto.getMsgType() != null ? dto.getMsgType() : (byte) 1;

        // 敏感词校验（议价卡片也校验其中的留言内容）
        String textToCheck = content;
        if (msgType == 4) {
            try {
                JsonNode node = objectMapper.readTree(content);
                if (node.isObject()) {
                    ObjectNode obj = (ObjectNode) node;
                    if (!obj.has("status")) {
                        obj.put("status", "PENDING");
                    }
                    if (dto.getIdleId() != null && !obj.has("idleId")) {
                        obj.put("idleId", dto.getIdleId());
                    }
                    textToCheck = obj.path("note").asText("");
                    content = objectMapper.writeValueAsString(obj);
                }
            } catch (Exception ignored) {
            }
        }

        List<String> badWords = sensitiveWordFilter.findSensitiveWords(textToCheck);
        if (!badWords.isEmpty()) {
            throw new BusinessException(ErrorMsg.SENSITIVE_WORD_HIT,
                    "消息包含违规词：" + String.join("、", badWords));
        }

        ChatMessage msg = new ChatMessage();
        msg.setSenderId(senderId);
        msg.setReceiverId(dto.getReceiverId());
        msg.setIdleId(dto.getIdleId());
        msg.setContent(content);
        msg.setMsgType(msgType);
        msg.setIsRead((byte) 0);
        msg.setCreateTime(new Date());
        chatMessageMapper.insert(msg);

        msg.setSender(sanitizeUser(userMapper.selectByPrimaryKey(senderId)));
        msg.setReceiver(sanitizeUser(userMapper.selectByPrimaryKey(dto.getReceiverId())));
        if (dto.getIdleId() != null) {
            msg.setIdleItem(idleItemMapper.selectByPrimaryKey(dto.getIdleId()));
        }

        // 实时推送给接收方和发送方多端
        Map<String, Object> wsEvent = Map.of("type", "CHAT_MESSAGE", "data", msg);
        chatSessionManager.pushToUser(dto.getReceiverId(), wsEvent);
        chatSessionManager.pushToUser(senderId, wsEvent);
        return msg;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ChatMessage respondBargain(Long operatorId, ChatBargainRespondDTO dto) {
        ChatMessage msg = chatMessageMapper.selectByPrimaryKey(dto.getMessageId());
        if (msg == null || msg.getMsgType() == null || msg.getMsgType() != 4) {
            throw new BusinessException(ErrorMsg.CHAT_ERROR, "议价消息不存在");
        }
        if (!msg.getReceiverId().equals(operatorId)) {
            throw new BusinessException(ErrorMsg.FORBIDDEN, "仅接收方可同意或拒绝该议价请求");
        }

        String updatedJson;
        String priceStr = "";
        String idleName = "该商品";
        try {
            JsonNode parsed = objectMapper.readTree(msg.getContent());
            if (!parsed.isObject()) {
                throw new BusinessException(ErrorMsg.CHAT_ERROR, "议价消息格式无效");
            }
            ObjectNode obj = (ObjectNode) parsed;
            String curStatus = obj.path("status").asText("PENDING");
            if (!"PENDING".equals(curStatus)) {
                throw new BusinessException(ErrorMsg.CHAT_ERROR, "该议价请求已处理，请勿重复操作");
            }
            boolean accepted = Boolean.TRUE.equals(dto.getAccepted());
            obj.put("status", accepted ? "ACCEPTED" : "REJECTED");
            if (StringUtils.hasText(dto.getReplyNote())) {
                obj.put("replyNote", dto.getReplyNote().trim());
            }
            priceStr = obj.path("price").asText("");
            idleName = obj.path("idleName").asText(idleName);
            updatedJson = objectMapper.writeValueAsString(obj);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(ErrorMsg.CHAT_ERROR, "议价数据解析失败");
        }

        chatMessageMapper.updateContent(msg.getId(), updatedJson);
        msg.setContent(updatedJson);
        msg.setSender(sanitizeUser(userMapper.selectByPrimaryKey(msg.getSenderId())));
        msg.setReceiver(sanitizeUser(userMapper.selectByPrimaryKey(msg.getReceiverId())));
        if (msg.getIdleId() != null) {
            IdleItem it = idleItemMapper.selectByPrimaryKey(msg.getIdleId());
            msg.setIdleItem(it);
            if (it != null && StringUtils.hasText(it.getIdleName())) {
                idleName = it.getIdleName();
            }
        }

        Map<String, Object> wsEvent = Map.of("type", "CHAT_MESSAGE_UPDATED", "data", msg);
        chatSessionManager.pushToUser(msg.getSenderId(), wsEvent);
        chatSessionManager.pushToUser(msg.getReceiverId(), wsEvent);

        boolean accepted = Boolean.TRUE.equals(dto.getAccepted());
        String title = accepted ? "对方已同意您的议价！" : "对方婉拒了您的议价";
        String body = accepted
                ? String.format("《%s》议价 ¥%s 已达成，可前往私信窗口按议价金额直接下单。", idleName, priceStr)
                : String.format("《%s》议价 ¥%s 未被接受，可继续在私信中协商。", idleName, priceStr);
        notificationService.notify(
                msg.getSenderId(),
                Notification.TYPE_CONSULT,
                title,
                body,
                msg.getIdleId(),
                "/message?peerId=" + operatorId + (msg.getIdleId() != null ? "&idleId=" + msg.getIdleId() : "")
        );
        return msg;
    }

    @Override
    public List<ChatSessionVo> getSessions(Long userId) {
        List<ChatMessage> recent = chatMessageMapper.selectRecentUserMessages(userId);
        if (recent.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, ChatMessage> latestByPeer = new LinkedHashMap<>();
        Set<Long> idleIds = new HashSet<>();
        for (ChatMessage m : recent) {
            Long peerId = m.getSenderId().equals(userId) ? m.getReceiverId() : m.getSenderId();
            latestByPeer.putIfAbsent(peerId, m);
            if (m.getIdleId() != null) {
                idleIds.add(m.getIdleId());
            }
        }

        Map<Long, User> userMap = new HashMap<>();
        if (!latestByPeer.isEmpty()) {
            for (User u : userMapper.findUserByList(new ArrayList<>(latestByPeer.keySet()))) {
                userMap.put(u.getId(), u);
            }
        }
        Map<Long, IdleItem> idleMap = new HashMap<>();
        if (!idleIds.isEmpty()) {
            for (IdleItem item : idleItemMapper.findIdleByList(new ArrayList<>(idleIds))) {
                idleMap.put(item.getId(), item);
            }
        }

        List<ChatSessionVo> result = new ArrayList<>();
        for (Map.Entry<Long, ChatMessage> entry : latestByPeer.entrySet()) {
            Long peerId = entry.getKey();
            ChatMessage lastMsg = entry.getValue();
            User peer = userMap.get(peerId);
            IdleItem idle = lastMsg.getIdleId() != null ? idleMap.get(lastMsg.getIdleId()) : null;
            int unread = chatMessageMapper.countUnreadFromSender(userId, peerId);

            result.add(ChatSessionVo.builder()
                    .peerId(peerId)
                    .peerNickname(peer != null ? peer.getNickname() : "校园用户")
                    .peerAvatar(peer != null ? peer.getAvatar() : "")
                    .peerAuthStatus(peer != null ? peer.getAuthStatus() : (byte) 0)
                    .lastIdleId(idle != null ? idle.getId() : null)
                    .lastIdleName(idle != null ? idle.getIdleName() : null)
                    .lastIdleImg(idle != null ? extractFirstImg(idle.getPictureList()) : null)
                    .lastContent(formatLastPreview(lastMsg))
                    .lastTime(lastMsg.getCreateTime())
                    .unreadCount(unread)
                    .build());
        }
        return result;
    }

    @Override
    public List<ChatMessage> getConversation(Long userId, Long peerId) {
        chatMessageMapper.markAsRead(userId, peerId);
        List<ChatMessage> list = chatMessageMapper.selectConversation(userId, peerId);
        if (list.isEmpty()) {
            return list;
        }
        Map<Long, User> userMap = new HashMap<>();
        for (User u : userMapper.findUserByList(List.of(userId, peerId))) {
            userMap.put(u.getId(), sanitizeUser(u));
        }
        Set<Long> idleIds = new HashSet<>();
        for (ChatMessage m : list) {
            if (m.getIdleId() != null) idleIds.add(m.getIdleId());
        }
        Map<Long, IdleItem> idleMap = new HashMap<>();
        if (!idleIds.isEmpty()) {
            for (IdleItem item : idleItemMapper.findIdleByList(new ArrayList<>(idleIds))) {
                idleMap.put(item.getId(), item);
            }
        }
        for (ChatMessage m : list) {
            m.setSender(userMap.get(m.getSenderId()));
            m.setReceiver(userMap.get(m.getReceiverId()));
            if (m.getIdleId() != null) {
                m.setIdleItem(idleMap.get(m.getIdleId()));
            }
        }
        return list;
    }

    @Override
    public int getUnreadCount(Long userId) {
        return chatMessageMapper.countUnread(userId);
    }

    private String formatLastPreview(ChatMessage msg) {
        if (msg.getMsgType() != null && msg.getMsgType() == 4) {
            try {
                JsonNode node = objectMapper.readTree(msg.getContent());
                String price = node.path("price").asText("");
                return "[议价卡片] 期望成交价 ¥" + price;
            } catch (Exception ignored) {
                return "[议价卡片]";
            }
        }
        if (msg.getMsgType() != null && msg.getMsgType() == 3) {
            return "[自提约定] " + msg.getContent();
        }
        return msg.getContent();
    }

    private User sanitizeUser(User u) {
        if (u == null) return null;
        User pub = new User();
        pub.setId(u.getId());
        pub.setNickname(u.getNickname());
        pub.setAvatar(u.getAvatar());
        pub.setAuthStatus(u.getAuthStatus());
        pub.setCreditScore(u.getCreditScore());
        pub.setCollege(u.getCollege());
        return pub;
    }

    private String extractFirstImg(String pictureList) {
        if (pictureList == null || pictureList.isBlank()) return "";
        try {
            JsonNode arr = objectMapper.readTree(pictureList);
            if (arr.isArray() && !arr.isEmpty()) {
                return arr.get(0).asText("");
            }
        } catch (Exception ignored) {
        }
        return "";
    }
}
