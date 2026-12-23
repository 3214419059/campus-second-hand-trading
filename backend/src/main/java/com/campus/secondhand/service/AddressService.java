package com.campus.secondhand.service;

import com.campus.secondhand.entity.Address;

import java.util.List;

public interface AddressService {
    /**
     * 获取一个用户的所有地址信息
     * @param userId
     * @return
     */
    List<Address> getAddressByUser(Long userId);

    /**
     * 获取单个地址的信息
     * @param id
     * @param userId
     * @return
     */
    Address getAddressById(Long id,Long userId);

    /**
     * 新增地址信息
     * @param addressModel
     * @return
     */
    boolean addAddress(Address addressModel);

    /**
     * 修改地址信息
     * @param addressModel
     * @return
     */
    boolean updateAddress(Address addressModel);

    /**
     * 删除地址信息
     * @param addressModel
     * @return
     */
    boolean deleteAddress(Address addressModel);
}
