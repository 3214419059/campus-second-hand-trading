package com.campus.secondhand.mapper;

import com.campus.secondhand.entity.BrowseHistory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

@Mapper
public interface BrowseHistoryMapper {

    int upsertHistory(@Param("userId") Long userId, @Param("idleId") Long idleId, @Param("viewTime") Date viewTime);

    List<BrowseHistory> selectByUserId(@Param("userId") Long userId, @Param("limit") int limit);

    int deleteByIdAndUser(@Param("id") Long id, @Param("userId") Long userId);

    int clearByUserId(@Param("userId") Long userId);
}
