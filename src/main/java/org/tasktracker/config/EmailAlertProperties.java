package org.tasktracker.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "alert.email")
@Getter
@Setter
public class EmailAlertProperties {

    /**
     * true: gửi cảnh báo qua kênh Email song song với Telegram.
     * false: chỉ dùng kênh Telegram (mặc định).
     */
    private boolean dispatch = false;

    /**
     * false: dùng MockEmailAlertServiceImpl (log console).
     * true: dùng SmtpEmailAlertServiceImpl (yêu cầu cấu hình spring.mail.*).
     */
    private boolean enabled = false;

    private String fromAddress = "no-reply@tasktracker.local";

    private String subjectPrefix = "[Task & Alert Tracker]";
}
