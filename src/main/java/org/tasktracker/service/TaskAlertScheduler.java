package org.tasktracker.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.tasktracker.model.*;
import org.tasktracker.repository.AlertAuditLogRepository;
import org.tasktracker.repository.TaskRepository;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class TaskAlertScheduler {
    @Autowired
    private TaskRepository taskRepository;
    @Autowired
    private AlertAuditLogRepository alertAuditLogRepository;
    private Logger log = LoggerFactory.getLogger(TaskAlertScheduler.class);
    @Transactional
    @Scheduled(fixedRate = 60000 ) //1000*60*60*24
    public void checkAndSendTaskAlerts() {
        LocalDateTime warningThreshold = LocalDateTime.now().plusDays(1);
        List<Task> upcomingTasks = taskRepository.findByIsActiveTrueAndIsAlertedFalseAndDueDateLessThanEqual(warningThreshold);
        log.info("Bắt đầu quét các task quá hạn và gửi thông báo cho người dùng");
        if (upcomingTasks.isEmpty()) {
            log.info("Không có task nào sắp quá hạn");
            return;
        }
        for(Task task : upcomingTasks){
//            log.info("Task {} sắp quá hạn, gửi thông báo cho người dùng",
//                    task.getRootTaskId(),
//                    task.getTitle(),
//                    task.getDueDate());
//            task.setIsAlerted(true);
//            AlertAuditLog alertAuditLog = new AlertAuditLog();
//            alertAuditLog.setSentToUser(task.getAssignees());
//            alertAuditLog.setAlertTask(task);
//            alertAuditLog.setChanelAlert(AlertChanel.TELEGRAM);
//            alertAuditLog.setSentAt(LocalDateTime.now());
//            try {
//                alertAuditLog.setStatus(AlertStatus.SUCCEEDED);
//            } catch (Exception e) {
//                log.error("Lỗi khi lưu log thông báo cho task {}: {}", task.getRootTaskId(), e.getMessage());
//                alertAuditLog.setStatus(AlertStatus.FAILED);
//                alertAuditLog.setErrorMessage(e.getMessage());
//            }
//            alertAuditLogRepository.save(alertAuditLog);
            if (task.getAssignees() != null && !task.getAssignees().isEmpty()) {
                for (User assignee : task.getAssignees()) {
                    AlertAuditLog alertAuditLog = new AlertAuditLog();
                    alertAuditLog.setAlertTask(task);
                    alertAuditLog.setSentToUser(assignee); // Truyền từng User đơn lẻ vào
                    alertAuditLog.setChanelAlert(AlertChanel.TELEGRAM);
                    alertAuditLog.setSentAt(LocalDateTime.now());

                    try {
                        // TODO: TelegramBotService.sendNotification(assignee, task);
                        alertAuditLog.setStatus(AlertStatus.SUCCEEDED);
                    } catch (Exception e) {
                        alertAuditLog.setStatus(AlertStatus.FAILED);
                        alertAuditLog.setErrorMessage(e.getMessage());
                    }

                    alertAuditLogRepository.save(alertAuditLog);
                }
            }
            task.setIsAlerted(true);
        }
        taskRepository.saveAll(upcomingTasks);
        log.info("Hoàn tất xử lý cảnh báo cho {} task.", upcomingTasks.size());
    }
}
