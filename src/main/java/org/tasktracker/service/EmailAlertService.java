package org.tasktracker.service;

public interface EmailAlertService {

    /**
     * Gửi email cảnh báo trễ hạn tới địa chỉ email của người thực hiện.
     */
    void sendOverdueAlert(String toEmail, String subject, String messageContent);
}
