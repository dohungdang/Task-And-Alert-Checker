package org.tasktracker.service;

public interface TelegramBotService {

    /**
     * Gửi tin nhắn cảnh báo tới Telegram Chat ID của người thực hiện.
     * Ném exception nếu gửi thất bại để luồng audit log ghi nhận trạng thái FAILED.
     */
    void sendOverdueAlert(Long telegramChatId, String messageContent);
}
