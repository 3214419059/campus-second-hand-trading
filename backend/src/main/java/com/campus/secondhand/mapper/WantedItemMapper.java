package com.campus.secondhand.mapper;

import com.campus.secondhand.entity.WantedItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface WantedItemMapper {

    int insert(WantedItem record);

    WantedItem selectByPrimaryKey(Long id);

    List<WantedItem> selectByUserId(@Param("userId") Long userId);

    List<WantedItem> searchWantedItems(@Param("keyword") String keyword,
                                       @Param("categoryLabel") Integer categoryLabel,
                                       @Param("status") Integer status,
                                       @Param("begin") int begin,
                                       @Param("nums") int nums);

    int countSearchWantedItems(@Param("keyword") String keyword,
                               @Param("categoryLabel") Integer categoryLabel,
                               @Param("status") Integer status);

    int updateByPrimaryKeySelective(WantedItem record);
}
