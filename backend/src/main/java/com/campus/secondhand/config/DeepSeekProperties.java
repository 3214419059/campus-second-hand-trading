package com.campus.secondhand.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * DeepSeek Flash 多模态图像识别配置属性
 */
@Data
@Component
@ConfigurationProperties(prefix = "deepseek")
public class DeepSeekProperties {

    private boolean enabled = true;

    private String apiKey;

    /**
     * 本地私有配置专用 Key（用于 application-local.yml），优先级高于系统环境变量 DEEPSEEK_API_KEY，
     * 防止本机残留的旧 DEEPSEEK_API_KEY 环境变量通过 Spring Boot 松散绑定覆盖本地配置导致 401
     */
    private String localApiKey;

    private String model = "deepseek-flash";

    private String baseUrl = "https://api.deepseek.com";

    private int timeoutSeconds = 25;

    private String proxyHost;

    private int proxyPort = 0;

    public String resolveApiKey() {
        if (StringUtils.hasText(localApiKey)) {
            return localApiKey.trim();
        }
        return StringUtils.hasText(apiKey) ? apiKey.trim() : "";
    }

    public boolean isConfigured() {
        return enabled && StringUtils.hasText(resolveApiKey());
    }
}
