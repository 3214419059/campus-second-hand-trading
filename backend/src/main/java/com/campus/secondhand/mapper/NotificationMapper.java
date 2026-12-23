package com.campus.secondhand.mapper;

import com.campus.secondhand.entity.Notification;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface NotificationMapper {

    int insert(Notification record);

    List<Notification> selectByUser(@Param("userId") Long userId,
                                    @Param("type") String type,
                                    @Param("limit") int limit);

    int countUnread(@Param("userId") Long userId);

    List<Map<String, Object>> countUnreadGrouped(@Param("userId") Long userId);

    int markRead(@Param("id") Long id, @Param("userId") Long userId);

    int markAllRead(@Param("userId") Long userId, @Param("type") String type);
}
