package com.campus.secondhand.mapper;

import com.campus.secondhand.entity.ChatMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ChatMessageMapper {

    int insert(ChatMessage record);

    ChatMessage selectByPrimaryKey(@Param("id") Long id);

    int updateContent(@Param("id") Long id, @Param("content") String content);

    List<ChatMessage> selectConversation(@Param("userId") Long userId, @Param("peerId") Long peerId);

    List<ChatMessage> selectRecentUserMessages(@Param("userId") Long userId);

    int markAsRead(@Param("receiverId") Long receiverId, @Param("senderId") Long senderId);

    int countUnread(@Param("receiverId") Long receiverId);

    int countUnreadFromSender(@Param("receiverId") Long receiverId, @Param("senderId") Long senderId);
}
