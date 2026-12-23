package com.campus.secondhand.service.impl;

import com.campus.secondhand.entity.Admin;
import com.campus.secondhand.mapper.AdminMapper;
import com.campus.secondhand.service.AdminService;
import com.campus.secondhand.vo.PageVo;
import jakarta.annotation.Resource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminServiceImpl implements AdminService {

    @Resource
    private AdminMapper adminMapper;

    @Resource
    private PasswordEncoder passwordEncoder;

    @Override
    public Admin login(String accountNumber, String adminPassword) {
        Admin admin = adminMapper.selectByAccountNumber(accountNumber);
        if (admin == null || admin.getAdminPassword() == null) {
            return null;
        }
        if (!passwordEncoder.matches(adminPassword, admin.getAdminPassword())) {
            return null;
        }
        admin.setAdminPassword(null);
        return admin;
    }

    @Override
    public Admin getAdminById(Long id) {
        Admin admin = adminMapper.selectByPrimaryKey(id);
        if (admin != null) {
            admin.setAdminPassword(null);
        }
        return admin;
    }

    @Override
    public PageVo<Admin> getAdminList(int page, int nums) {
        List<Admin> list = adminMapper.getList((page - 1) * nums, nums);
        int count = adminMapper.getCount();
        return new PageVo<>(list, count);
    }

    @Override
    public boolean addAdmin(Admin adminModel) {
        adminModel.setAdminPassword(passwordEncoder.encode(adminModel.getAdminPassword()));
        boolean inserted = adminMapper.insert(adminModel) == 1;
        adminModel.setAdminPassword(null);
        return inserted;
    }
}
