package com.campus.secondhand.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 校园身份认证与验证码配置属性
 */
@Data
@Component
@ConfigurationProperties(prefix = "campus.auth")
public class CampusAuthProperties {

    /**
     * 校园邮箱后缀要求（默认 .edu.cn）
     */
    private String emailSuffix = ".edu.cn";

    /**
     * 验证码有效时长（秒），默认 5 分钟
     */
    private long codeExpireSeconds = 300L;

    /**
     * 是否要求通过校园实名认证后方可发布商品或下单
     */
    private boolean requireVerifyForTrade = true;

    /**
     * 发布商品所需的最低校园信用分（低于该分数禁止发布上架，设为 0 可关闭校验）
     */
    private int minCreditScoreForPublish = 60;

    /**
     * 是否启用真实 SMTP 发送邮件
     */
    private boolean mailEnabled = false;
}
