package com.campus.secondhand.service.impl;

import com.campus.secondhand.mapper.AddressMapper;
import com.campus.secondhand.entity.Address;
import com.campus.secondhand.service.AddressService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.util.List;

@Service
public class AddressServiceImpl implements AddressService {

    @Resource
    private AddressMapper addressMapper;

    /**
     * 查询一个用户的所有地址信息
     * 数据库对user_id建索引，加速查询
     * @param userId
     * @return
     */
    public List<Address> getAddressByUser(Long userId){
        return addressMapper.getAddressByUser(userId);
    }

    /**
     * 通过地址id查询地址的信息
     * 同时验证用户身份
     * @param id
     * @param userId
     * @return
     */
    public Address getAddressById(Long id,Long userId){
        Address addressModel=addressMapper.selectByPrimaryKey(id);
        if(userId.equals(addressModel.getUserId())){
            return addressModel;
        }
        return null;
    }

    /**
     * 新增地址，默认地址的处理逻辑待优化
     * @param addressModel
     * @return
     */
    //取消使用事务，不存在并发修改一个用户的地址信息
    public boolean addAddress(Address addressModel){
        if(addressModel.getDefaultFlag()){
            Address a=new Address();
            a.setDefaultFlag(false);
            a.setUserId(addressModel.getUserId());
            //将一个用户的所有地址改为非默认地址，需要优化，sql增加判断条件default_flag=1，减少更新记录的数目
            addressMapper.updateByUserIdSelective(a);
        }else {
            //判断是否有默认地址，若无，则将当前地址设为默认地址
            List<Address> list=addressMapper.getDefaultAddress(addressModel.getUserId());
            //可优化，改为count统计，不用返回地址数据，减少io
            if(null==list||0==list.size()){
                addressModel.setDefaultFlag(true);
            }
        }
        return addressMapper.insert(addressModel)==1;
    }

    /**
     * 更新地址信息，同时要验证用户身份（未验证）
     *
     * @param addressModel
     * @return
     */
    //取消使用事务，不存在并发修改一个用户的地址信息
    public boolean updateAddress(Address addressModel){
        if(addressModel.getDefaultFlag()){
            //同新增地址时的逻辑
            Address a=new Address();
            a.setDefaultFlag(false);
            a.setUserId(addressModel.getUserId());
            addressMapper.updateByUserIdSelective(a);
        }else{
            //若取消默认地址，则将第一个地址设置为默认地址
            List<Address> list=addressMapper.getAddressByUser(addressModel.getUserId());
            for(Address a:list){
                if(a.getDefaultFlag()&& a.getId().equals(addressModel.getId())){
                    Address a1=new Address();
                    a1.setId(list.get(0).getId());
                    a1.setDefaultFlag(true);
                    return addressMapper.updateByPrimaryKeySelective(addressModel)==1&&
                            addressMapper.updateByPrimaryKeySelective(a1)==1;
                }
            }
        }
        return addressMapper.updateByPrimaryKeySelective(addressModel)==1;
    }

    /**
     * 删除地址，同时要验证用户身份
     * @param addressModel
     * @return
     */
    public boolean deleteAddress(Address addressModel){
        return addressMapper.deleteByPrimaryKeyAndUser(addressModel.getId(),addressModel.getUserId())==1;
    }
}
