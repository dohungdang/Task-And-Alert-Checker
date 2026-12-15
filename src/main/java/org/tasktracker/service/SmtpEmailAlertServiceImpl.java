package org.tasktracker.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.tasktracker.config.EmailAlertProperties;

@Service
@ConditionalOnProperty(prefix = "alert.email", name = "enabled", havingValue = "true")
public class SmtpEmailAlertServiceImpl implements EmailAlertService {

    private static final Logger log = LoggerFactory.getLogger(SmtpEmailAlertServiceImpl.class);

    private final EmailAlertProperties emailAlertProperties;
    private final ObjectProvider<JavaMailSender> mailSenderProvider;

    public SmtpEmailAlertServiceImpl(
            EmailAlertProperties emailAlertProperties,
            ObjectProvider<JavaMailSender> mailSenderProvider
    ) {
        this.emailAlertProperties = emailAlertProperties;
        this.mailSenderProvider = mailSenderProvider;
    }

    @Override
    public void sendOverdueAlert(String toEmail, String subject, String messageContent) {
        if (toEmail == null || toEmail.isBlank()) {
            throw new IllegalArgumentException("Email người nhận không hợp lệ");
        }
        if (messageContent == null || messageContent.isBlank()) {
            throw new IllegalArgumentException("Nội dung cảnh báo Email không được để trống");
        }

        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        if (mailSender == null) {
            throw new IllegalStateException("Chưa cấu hình spring.mail.* (JavaMailSender không khả dụng)");
        }

        SimpleMailMessage mailMessage = new SimpleMailMessage();
        if (emailAlertProperties.getFromAddress() != null && !emailAlertProperties.getFromAddress().isBlank()) {
            mailMessage.setFrom(emailAlertProperties.getFromAddress());
        }
        mailMessage.setTo(toEmail.trim());
        mailMessage.setSubject(subject);
        mailMessage.setText(messageContent);

        mailSender.send(mailMessage);
        log.info("Đã gửi email cảnh báo thành công tới {}", toEmail);
    }
}
