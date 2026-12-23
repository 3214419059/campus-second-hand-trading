package com.campus.secondhand.mapper;

import com.campus.secondhand.entity.Report;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ReportMapper {

    int insert(Report record);

    Report selectByPrimaryKey(@Param("id") Long id);

    List<Report> selectByReporterId(@Param("reporterId") Long reporterId);

    List<Report> selectByStatus(@Param("status") Integer status, @Param("begin") int begin, @Param("nums") int nums);

    int countByStatus(@Param("status") Integer status);

    int updateHandleStatus(Report record);
}
