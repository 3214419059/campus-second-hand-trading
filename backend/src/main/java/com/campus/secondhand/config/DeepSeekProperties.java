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

    private String model = "deepseek-flash";

    private String baseUrl = "https://api.deepseek.com";

    private int timeoutSeconds = 25;

    private String proxyHost;

    private int proxyPort = 0;

    public boolean isConfigured() {
        return enabled && StringUtils.hasText(apiKey);
    }
}
