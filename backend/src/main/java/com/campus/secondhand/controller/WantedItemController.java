package com.campus.secondhand.controller;

import com.campus.secondhand.dto.WantedItemCreateDTO;
import com.campus.secondhand.dto.WantedItemQueryDTO;
import com.campus.secondhand.dto.WantedItemUpdateDTO;
import com.campus.secondhand.security.SecurityUtils;
import com.campus.secondhand.service.WantedItemService;
import com.campus.secondhand.vo.ResultVo;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 校内求购发布与求购广场接口
 */
@RestController
@RequestMapping("/wanted")
@RequiredArgsConstructor
public class WantedItemController {

    private final WantedItemService wantedItemService;

    @PostMapping("/add")
    public ResultVo<?> createWanted(@Valid @RequestBody WantedItemCreateDTO dto) {
        Long userId = SecurityUtils.getCurrentUserId();
        return ResultVo.success(wantedItemService.createWantedItem(userId, dto));
    }

    @GetMapping("/list")
    public ResultVo<?> listWanted(WantedItemQueryDTO queryDTO) {
        return ResultVo.success(wantedItemService.searchWantedItems(queryDTO));
    }

    @GetMapping("/my")
    public ResultVo<?> myWanted() {
        Long userId = SecurityUtils.getCurrentUserId();
        return ResultVo.success(wantedItemService.getMyWantedItems(userId));
    }

    @PostMapping("/update")
    public ResultVo<?> updateWanted(@Valid @RequestBody WantedItemUpdateDTO dto) {
        Long userId = SecurityUtils.getCurrentUserId();
        return ResultVo.success(wantedItemService.updateWantedItem(userId, dto));
    }

    @DeleteMapping("/{id}")
    public ResultVo<?> deleteWanted(@PathVariable("id") Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        return ResultVo.success(wantedItemService.deleteWantedItem(userId, id));
    }
}
