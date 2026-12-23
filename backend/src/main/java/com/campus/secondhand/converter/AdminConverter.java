package com.campus.secondhand.converter;

import com.campus.secondhand.dto.AdminCreateDTO;
import com.campus.secondhand.entity.Admin;

/**
 * 管理员 DTO 与实体转换器
 */
public final class AdminConverter {

    private AdminConverter() {
    }

    public static Admin toEntity(AdminCreateDTO dto) {
        Admin admin = new Admin();
        admin.setAccountNumber(dto.getAccountNumber());
        admin.setAdminPassword(dto.getAdminPassword());
        admin.setAdminName(dto.getAdminName());
        return admin;
    }
}
