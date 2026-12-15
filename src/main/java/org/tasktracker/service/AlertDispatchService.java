package org.tasktracker.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.tasktracker.config.EmailAlertProperties;
import org.tasktracker.dto.alert.OverdueTaskAlertPayload;
import org.tasktracker.model.AlertAuditLog;
import org.tasktracker.model.AlertChanel;
import org.tasktracker.model.AlertStatus;
import org.tasktracker.repository.AlertAuditLogRepository;
import org.tasktracker.repository.TaskRepository;
import org.tasktracker.repository.UserRepository;

import java.time.LocalDateTime;

@Service
public class AlertDispatchService {

    private static final Logger log = LoggerFactory.getLogger(AlertDispatchService.class);

    private final TelegramBotService telegramBotService;
    private final EmailAlertService emailAlertService;
    private final EmailAlertProperties emailAlertProperties;
    private final AlertAuditLogRepository alertAuditLogRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public AlertDispatchService(
            TelegramBotService telegramBotService,
            EmailAlertService emailAlertService,
            EmailAlertProperties emailAlertProperties,
            AlertAuditLogRepository alertAuditLogRepository,
            TaskRepository taskRepository,
            UserRepository userRepository
    ) {
        this.telegramBotService = telegramBotService;
        this.emailAlertService = emailAlertService;
        this.emailAlertProperties = emailAlertProperties;
        this.alertAuditLogRepository = alertAuditLogRepository;
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    @Async
    @Transactional
    public void dispatchOverdueTelegramAlert(OverdueTaskAlertPayload payload) {
        dispatchAlert(payload, AlertChanel.TELEGRAM,
                () -> telegramBotService.sendOverdueAlert(payload.telegramChatId(), payload.messageContent()));
    }

    @Async
    @Transactional
    public void dispatchOverdueEmailAlert(OverdueTaskAlertPayload payload) {
        String prefix = emailAlertProperties.getSubjectPrefix() != null
                ? emailAlertProperties.getSubjectPrefix().trim()
                : "[Task & Alert Tracker]";
        String subject = prefix + " Cảnh báo trễ hạn: " + payload.taskTitle() + " (" + payload.rootTaskId() + ")";
        dispatchAlert(payload, AlertChanel.EMAIL,
                () -> emailAlertService.sendOverdueAlert(payload.assigneeEmail(), subject, payload.messageContent()));
    }

    private void dispatchAlert(OverdueTaskAlertPayload payload, AlertChanel channel, Runnable sender) {
        AlertAuditLog auditLog = new AlertAuditLog();
        auditLog.setAlertTask(taskRepository.getReferenceById(payload.taskId()));
        auditLog.setSentToUser(userRepository.getReferenceById(payload.assigneeId()));
        auditLog.setChanelAlert(channel);
        auditLog.setSentAt(LocalDateTime.now());
        auditLog.setMessageContent(payload.messageContent());

        try {
            sender.run();
            auditLog.setStatus(AlertStatus.SUCCEEDED);
        } catch (Exception e) {
            log.error("Gửi cảnh báo {} thất bại cho task {} tới user {}: {}",
                    channel.getLabel(), payload.rootTaskId(), payload.assigneeUsername(), e.getMessage());
            auditLog.setStatus(AlertStatus.FAILED);
            auditLog.setErrorMessage(truncateErrorMessage(e.getMessage()));
        }

        alertAuditLogRepository.save(auditLog);
    }

    private String truncateErrorMessage(String errorMessage) {
        if (errorMessage == null) {
            return null;
        }
        return errorMessage.length() > 250 ? errorMessage.substring(0, 250) : errorMessage;
    }
}
