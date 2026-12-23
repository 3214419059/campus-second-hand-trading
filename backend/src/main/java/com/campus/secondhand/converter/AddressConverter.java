package com.campus.secondhand.converter;

import com.campus.secondhand.dto.AddressDeleteDTO;
import com.campus.secondhand.dto.AddressSaveDTO;
import com.campus.secondhand.dto.AddressUpdateDTO;
import com.campus.secondhand.entity.Address;

/**
 * 收货地址 DTO 与实体转换器
 */
public final class AddressConverter {

    private AddressConverter() {
    }

    public static Address toEntity(AddressSaveDTO dto, Long userId) {
        Address address = new Address();
        address.setUserId(userId);
        address.setConsigneeName(dto.getConsigneeName());
        address.setConsigneePhone(dto.getConsigneePhone());
        address.setProvinceName(dto.getProvinceName());
        address.setCityName(dto.getCityName());
        address.setRegionName(dto.getRegionName());
        address.setDetailAddress(dto.getDetailAddress());
        address.setDefaultFlag(Boolean.TRUE.equals(dto.getDefaultFlag()));
        return address;
    }

    public static Address toEntity(AddressUpdateDTO dto, Long userId) {
        Address address = new Address();
        address.setId(dto.getId());
        address.setUserId(userId);
        address.setConsigneeName(dto.getConsigneeName());
        address.setConsigneePhone(dto.getConsigneePhone());
        address.setProvinceName(dto.getProvinceName());
        address.setCityName(dto.getCityName());
        address.setRegionName(dto.getRegionName());
        address.setDetailAddress(dto.getDetailAddress());
        address.setDefaultFlag(dto.getDefaultFlag());
        return address;
    }

    public static Address toEntity(AddressDeleteDTO dto, Long userId) {
        Address address = new Address();
        address.setId(dto.getId());
        address.setUserId(userId);
        return address;
    }
}
