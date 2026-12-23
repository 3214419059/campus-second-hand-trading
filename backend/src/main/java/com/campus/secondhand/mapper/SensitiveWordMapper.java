package com.campus.secondhand.mapper;

import com.campus.secondhand.entity.SensitiveWord;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface SensitiveWordMapper {

    List<String> selectAllEnabledWords();

    List<SensitiveWord> selectAll();

    int insert(SensitiveWord word);

    int deleteByPrimaryKey(Long id);
}
