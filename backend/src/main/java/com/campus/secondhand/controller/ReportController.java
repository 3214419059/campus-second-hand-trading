package com.campus.secondhand.controller;

import com.campus.secondhand.dto.ReportCreateDTO;
import com.campus.secondhand.security.SecurityUtils;
import com.campus.secondhand.service.ReportService;
import com.campus.secondhand.vo.ResultVo;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 用户违规举报接口
 */
@RestController
@RequestMapping("/report")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @PostMapping("/add")
    public ResultVo<?> submitReport(@Valid @RequestBody ReportCreateDTO dto) {
        Long userId = SecurityUtils.getCurrentUserId();
        return ResultVo.success(reportService.submitReport(userId, dto));
    }

    @GetMapping("/my")
    public ResultVo<?> getMyReports() {
        Long userId = SecurityUtils.getCurrentUserId();
        return ResultVo.success(reportService.getMyReports(userId));
    }
}
