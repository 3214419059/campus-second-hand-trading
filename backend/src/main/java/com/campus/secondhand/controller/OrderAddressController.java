package com.campus.secondhand.controller;

import com.campus.secondhand.common.enums.ErrorMsg;
import com.campus.secondhand.converter.OrderAddressConverter;
import com.campus.secondhand.dto.OrderAddressCreateDTO;
import com.campus.secondhand.dto.OrderAddressUpdateDTO;
import com.campus.secondhand.entity.OrderAddress;
import com.campus.secondhand.service.OrderAddressService;
import com.campus.secondhand.vo.ResultVo;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 订单收货地址接口
 */
@RestController
@RequestMapping("/order-address")
@RequiredArgsConstructor
public class OrderAddressController {

    private final OrderAddressService orderAddressService;

    @PostMapping("/add")
    public ResultVo<?> addOrderAddress(@Valid @RequestBody OrderAddressCreateDTO dto) {
        OrderAddress orderAddress = OrderAddressConverter.toEntity(dto);
        return ResultVo.success(orderAddressService.addOrderAddress(orderAddress));
    }

    @PostMapping("/update")
    public ResultVo<?> updateOrderAddress(@Valid @RequestBody OrderAddressUpdateDTO dto) {
        OrderAddress orderAddress = OrderAddressConverter.toEntity(dto);
        if (orderAddressService.updateOrderAddress(orderAddress)) {
            return ResultVo.success(orderAddress);
        }
        return ResultVo.fail(ErrorMsg.SYSTEM_ERROR);
    }

    @GetMapping("/info")
    public ResultVo<?> getOrderAddress(@RequestParam("orderId") Long orderId) {
        return ResultVo.success(orderAddressService.getOrderAddress(orderId));
    }
}
