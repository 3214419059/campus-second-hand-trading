package com.campus.secondhand.controller;

import com.campus.secondhand.common.enums.ErrorMsg;
import com.campus.secondhand.converter.AddressConverter;
import com.campus.secondhand.dto.AddressDeleteDTO;
import com.campus.secondhand.dto.AddressSaveDTO;
import com.campus.secondhand.dto.AddressUpdateDTO;
import com.campus.secondhand.entity.Address;
import com.campus.secondhand.security.SecurityUtils;
import com.campus.secondhand.service.AddressService;
import com.campus.secondhand.vo.ResultVo;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 收货地址管理接口
 */
@RestController
@RequestMapping("/address")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;

    @GetMapping("/info")
    public ResultVo<?> getAddress(@RequestParam(value = "id", required = false) Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        if (id == null) {
            return ResultVo.success(addressService.getAddressByUser(userId));
        }
        return ResultVo.success(addressService.getAddressById(id, userId));
    }

    @PostMapping("/add")
    public ResultVo<?> addAddress(@Valid @RequestBody AddressSaveDTO dto) {
        Long userId = SecurityUtils.getCurrentUserId();
        Address address = AddressConverter.toEntity(dto, userId);
        if (addressService.addAddress(address)) {
            return ResultVo.success(address);
        }
        return ResultVo.fail(ErrorMsg.SYSTEM_ERROR);
    }

    @PostMapping("/update")
    public ResultVo<?> updateAddress(@Valid @RequestBody AddressUpdateDTO dto) {
        Long userId = SecurityUtils.getCurrentUserId();
        Address address = AddressConverter.toEntity(dto, userId);
        if (addressService.updateAddress(address)) {
            return ResultVo.success();
        }
        return ResultVo.fail(ErrorMsg.SYSTEM_ERROR);
    }

    @PostMapping("/delete")
    public ResultVo<?> deleteAddress(@Valid @RequestBody AddressDeleteDTO dto) {
        Long userId = SecurityUtils.getCurrentUserId();
        Address address = AddressConverter.toEntity(dto, userId);
        if (addressService.deleteAddress(address)) {
            return ResultVo.success();
        }
        return ResultVo.fail(ErrorMsg.SYSTEM_ERROR);
    }
}
