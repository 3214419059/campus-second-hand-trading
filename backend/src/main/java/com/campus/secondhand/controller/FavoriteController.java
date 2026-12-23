package com.campus.secondhand.controller;

import com.campus.secondhand.common.enums.ErrorMsg;
import com.campus.secondhand.converter.FavoriteConverter;
import com.campus.secondhand.dto.FavoriteAddDTO;
import com.campus.secondhand.entity.Favorite;
import com.campus.secondhand.security.SecurityUtils;
import com.campus.secondhand.service.FavoriteService;
import com.campus.secondhand.vo.ResultVo;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 收藏/购物车接口
 */
@RestController
@RequestMapping("/favorite")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;

    @PostMapping("/add")
    public ResultVo<?> addFavorite(@Valid @RequestBody FavoriteAddDTO dto) {
        Long userId = SecurityUtils.getCurrentUserId();
        Favorite favorite = FavoriteConverter.toEntity(dto, userId);
        if (favoriteService.addFavorite(favorite)) {
            return ResultVo.success(favorite.getId());
        }
        return ResultVo.fail(ErrorMsg.FAVORITE_EXIT);
    }

    @GetMapping("/delete")
    public ResultVo<?> deleteFavorite(@RequestParam("id") Long id) {
        if (favoriteService.deleteFavorite(id)) {
            return ResultVo.success();
        }
        return ResultVo.fail(ErrorMsg.SYSTEM_ERROR);
    }

    @GetMapping("/check")
    public ResultVo<?> checkFavorite(@RequestParam("idleId") Long idleId) {
        Long userId = SecurityUtils.getCurrentUserId();
        return ResultVo.success(favoriteService.isFavorite(userId, idleId));
    }

    @GetMapping("/my")
    public ResultVo<?> getMyFavorite() {
        Long userId = SecurityUtils.getCurrentUserId();
        return ResultVo.success(favoriteService.getAllFavorite(userId));
    }
}
