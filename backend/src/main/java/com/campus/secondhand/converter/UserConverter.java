package com.campus.secondhand.converter;

import com.campus.secondhand.dto.CampusVerifySubmitDTO;
import com.campus.secondhand.dto.UserProfileUpdateDTO;
import com.campus.secondhand.dto.UserRegisterDTO;
import com.campus.secondhand.entity.User;

import java.sql.Timestamp;

/**
 * 用户 DTO 与实体转换器
 */
public final class UserConverter {

    private static final String DEFAULT_AVATAR =
            "https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png";

    private UserConverter() {
    }

    public static User toEntity(UserRegisterDTO dto) {
        User user = new User();
        user.setAccountNumber(dto.getAccountNumber().trim());
        user.setUserPassword(dto.getUserPassword());
        user.setNickname(dto.getNickname().trim());
        user.setStudentNo(dto.getStudentNo().trim());
        user.setCampusEmail(dto.getCampusEmail().trim().toLowerCase());
        user.setCollege(dto.getCollege() != null ? dto.getCollege().trim() : null);
        user.setAvatar((dto.getAvatar() == null || dto.getAvatar().isBlank()) ? DEFAULT_AVATAR : dto.getAvatar());
        user.setSignInTime(new Timestamp(System.currentTimeMillis()));
        user.setUserStatus((byte) 0);
        user.setAuthStatus((byte) 0);
        user.setCreditScore(100);
        return user;
    }

    public static User toEntity(UserProfileUpdateDTO dto, Long userId) {
        User user = new User();
        user.setId(userId);
        user.setNickname(dto.getNickname());
        user.setAvatar(dto.getAvatar());
        return user;
    }

    public static User toVerifyEntity(CampusVerifySubmitDTO dto, Long userId) {
        User user = new User();
        user.setId(userId);
        user.setRealName(dto.getRealName().trim());
        user.setStudentNo(dto.getStudentNo().trim());
        user.setCollege(dto.getCollege().trim());
        user.setCampusCardUrl(dto.getCampusCardUrl().trim());
        user.setAuthStatus((byte) 1);
        user.setAuthRemark("");
        return user;
    }
}
