package com.campus.secondhand.controller;

import com.campus.secondhand.security.SecurityUtils;
import com.campus.secondhand.service.BrowseHistoryService;
import com.campus.secondhand.vo.ResultVo;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 用户浏览历史足迹接口
 */
@RestController
@RequestMapping("/history")
@RequiredArgsConstructor
public class BrowseHistoryController {

    private final BrowseHistoryService browseHistoryService;

    @GetMapping("/my")
    public ResultVo<?> getMyHistory(@RequestParam(value = "limit", defaultValue = "30") Integer limit) {
        Long userId = SecurityUtils.getCurrentUserId();
        return ResultVo.success(browseHistoryService.getMyHistory(userId, limit));
    }

    @DeleteMapping("/{id}")
    public ResultVo<?> deleteOne(@PathVariable("id") Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        browseHistoryService.deleteOne(id, userId);
        return ResultVo.success();
    }

    @DeleteMapping("/clear")
    public ResultVo<?> clearAll() {
        Long userId = SecurityUtils.getCurrentUserId();
        browseHistoryService.clearAll(userId);
        return ResultVo.success();
    }
}
