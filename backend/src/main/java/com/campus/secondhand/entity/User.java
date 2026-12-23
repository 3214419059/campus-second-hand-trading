package com.campus.secondhand.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 用户实体 sh_user（含校园身份认证与信用积分）
 */
@Data
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 自增主键
     */
    private Long id;

    /**
     * 账号（手机号）
     */
    private String accountNumber;

    /**
     * 登录密码（仅反序列化写入，禁止序列化返回给前端）
     */
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String userPassword;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 头像
     */
    private String avatar;

    /**
     * 注册时间
     */
    private Date signInTime;

    /**
     * 状态（0正常、1封禁）
     */
    private Byte userStatus;

    /**
     * 学号 / 工号
     */
    private String studentNo;

    /**
     * 校园邮箱
     */
    private String campusEmail;

    /**
     * 实名认证真实姓名
     */
    private String realName;

    /**
     * 所属院系
     */
    private String college;

    /**
     * 校园卡认证图片（OSS URL）
     */
    private String campusCardUrl;

    /**
     * 校园身份认证状态（0未认证、1审核中、2已认证、3已驳回）
     */
    private Byte authStatus;

    /**
     * 审核备注 / 驳回原因
     */
    private String authRemark;

    /**
     * 信用积分（初始 100，范围 0-120）
     */
    private Integer creditScore;
}
