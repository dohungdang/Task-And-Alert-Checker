package org.tasktracker.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(prefix = "alert.telegram", name = "enabled", havingValue = "false", matchIfMissing = true)
public class MockTelegramBotServiceImpl implements TelegramBotService {

    private static final Logger log = LoggerFactory.getLogger(MockTelegramBotServiceImpl.class);

    @Override
    public void sendOverdueAlert(Long telegramChatId, String messageContent) {
        if (telegramChatId == null || telegramChatId == 0) {
            throw new IllegalArgumentException("Telegram Chat ID không hợp lệ: " + telegramChatId);
        }
        if (messageContent == null || messageContent.isBlank()) {
            throw new IllegalArgumentException("Nội dung cảnh báo Telegram không được để trống");
        }
        log.info("[MOCK TELEGRAM] Giả lập gửi cảnh báo tới chatId={}: {}", telegramChatId, messageContent);
    }
}
