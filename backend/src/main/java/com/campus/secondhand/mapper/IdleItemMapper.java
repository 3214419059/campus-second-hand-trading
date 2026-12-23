package com.campus.secondhand.mapper;

import com.campus.secondhand.entity.IdleItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Mapper
public interface IdleItemMapper {
    int deleteByPrimaryKey(Long id);

    int insert(IdleItem record);

    int insertSelective(IdleItem record);

    IdleItem selectByPrimaryKey(Long id);

    List<IdleItem> getAllIdleItem(Long userId);

    List<IdleItem> selectOnlineByUserId(@Param("userId") Long userId);

    int countIdleItem(String findValue);

    int countIdleItemByLable(int idleLabel);

    int countIdleItemByStatus(int status);

    List<IdleItem> findIdleItem(String findValue, int begin, int nums);

    List<IdleItem> findIdleItem1(@Param("findValue") String findValue,
                                 @Param("status") int status,
                                 @Param("begin") int begin,
                                 @Param("nums") int nums);

    List<IdleItem> findIdleItemByLable(int idleLabel, int begin, int nums);

    List<IdleItem> getIdleItemByStatus(int status, int begin, int nums);

    List<IdleItem> searchIdleItems(@Param("findValue") String findValue,
                                   @Param("idleLabel") Integer idleLabel,
                                   @Param("minPrice") BigDecimal minPrice,
                                   @Param("maxPrice") BigDecimal maxPrice,
                                   @Param("itemCondition") String itemCondition,
                                   @Param("startTime") Date startTime,
                                   @Param("excludeUserId") Long excludeUserId,
                                   @Param("sortBy") String sortBy,
                                   @Param("begin") int begin,
                                   @Param("nums") int nums);

    int countSearchIdleItems(@Param("findValue") String findValue,
                             @Param("idleLabel") Integer idleLabel,
                             @Param("minPrice") BigDecimal minPrice,
                             @Param("maxPrice") BigDecimal maxPrice,
                             @Param("itemCondition") String itemCondition,
                             @Param("startTime") Date startTime,
                             @Param("excludeUserId") Long excludeUserId);

    int updateByPrimaryKeySelective(IdleItem record);

    int updateByPrimaryKey(IdleItem record);

    List<IdleItem> findIdleByList(List<Long> idList);

    List<Map<String, Object>> countItemsByCategory();
}
