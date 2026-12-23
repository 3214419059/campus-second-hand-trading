package com.campus.secondhand.service;

import com.campus.secondhand.dto.ReportCreateDTO;
import com.campus.secondhand.dto.ReportHandleDTO;
import com.campus.secondhand.entity.Report;
import com.campus.secondhand.vo.PageVo;

import java.util.List;

/**
 * 用户举报与后台审核风控服务
 */
public interface ReportService {

    Report submitReport(Long reporterId, ReportCreateDTO dto);

    List<Report> getMyReports(Long reporterId);

    PageVo<Report> getAdminReportList(Integer status, int page, int nums);

    boolean handleReport(Long adminId, ReportHandleDTO dto);
}
