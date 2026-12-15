package org.tasktracker.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "alert.telegram")
@Getter
@Setter
public class TelegramBotProperties {

    /**
     * false: dùng MockTelegramBotServiceImpl (log console, không gọi API thật).
     * true: dùng TelegramApiBotServiceImpl (yêu cầu cấu hình botToken và tích hợp HTTP call).
     */
    private boolean enabled = false;

    private String botToken = "";

    private String botUsername = "";

    private String apiBaseUrl = "https://api.telegram.org";

    private int connectTimeoutMs = 5000;

    private int readTimeoutMs = 10000;
}
