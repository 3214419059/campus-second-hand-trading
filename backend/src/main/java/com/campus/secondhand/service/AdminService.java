package com.campus.secondhand.service;

import com.campus.secondhand.entity.Admin;
import com.campus.secondhand.vo.PageVo;

public interface AdminService {

    Admin login(String accountNumber, String adminPassword);

    Admin getAdminById(Long id);

    PageVo<Admin> getAdminList(int page, int nums);

    boolean addAdmin(Admin adminModel);

}
