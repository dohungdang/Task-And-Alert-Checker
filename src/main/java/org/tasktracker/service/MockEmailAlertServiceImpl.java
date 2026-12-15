package org.tasktracker.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(prefix = "alert.email", name = "enabled", havingValue = "false", matchIfMissing = true)
public class MockEmailAlertServiceImpl implements EmailAlertService {

    private static final Logger log = LoggerFactory.getLogger(MockEmailAlertServiceImpl.class);

    @Override
    public void sendOverdueAlert(String toEmail, String subject, String messageContent) {
        if (toEmail == null || toEmail.isBlank()) {
            throw new IllegalArgumentException("Email người nhận không hợp lệ");
        }
        if (messageContent == null || messageContent.isBlank()) {
            throw new IllegalArgumentException("Nội dung cảnh báo Email không được để trống");
        }
        log.info("[MOCK EMAIL] Giả lập gửi cảnh báo tới email={}, subject={}: {}", toEmail, subject, messageContent);
    }
}
