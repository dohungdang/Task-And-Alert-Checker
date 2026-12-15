package org.tasktracker.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.tasktracker.config.EmailAlertProperties;
import org.tasktracker.dto.alert.OverdueTaskAlertPayload;
import org.tasktracker.model.Task;
import org.tasktracker.model.TaskStatus;
import org.tasktracker.model.User;
import org.tasktracker.repository.TaskRepository;

import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Component
public class TaskAlertScheduler {

    private static final Set<TaskStatus> STOPPED_STATUSES = EnumSet.of(TaskStatus.DONE, TaskStatus.CANCELLED);

    @Autowired
    private TaskRepository taskRepository;
    @Autowired
    private AlertMessageFormatter alertMessageFormatter;
    @Autowired
    private AlertDispatchService alertDispatchService;
    @Autowired
    private EmailAlertProperties emailAlertProperties;

    private final Logger log = LoggerFactory.getLogger(TaskAlertScheduler.class);

    @Transactional
    @Scheduled(fixedRateString = "${alert.scheduler.fixed-rate-ms:300000}")
    public void checkAndSendTaskAlerts() {
        LocalDateTime now = LocalDateTime.now();
        List<Task> overdueTasks = taskRepository.findOverdueTasksForAlert(STOPPED_STATUSES, now);
        log.info("Bắt đầu quét các task quá hạn và gửi thông báo cho người dùng");
        if (overdueTasks.isEmpty()) {
            log.info("Không có task nào quá hạn cần cảnh báo");
            return;
        }

        for (Task task : overdueTasks) {
            if (task.getAssignees() != null && !task.getAssignees().isEmpty()) {
                for (User assignee : task.getAssignees()) {
                    String messageContent = alertMessageFormatter.formatOverdueMessage(task, assignee, now);
                    String fullName = ((assignee.getLastName() != null ? assignee.getLastName() : "")
                            + " "
                            + (assignee.getFirstName() != null ? assignee.getFirstName() : "")).trim();

                    OverdueTaskAlertPayload payload = new OverdueTaskAlertPayload(
                            task.getId(),
                            task.getRootTaskId(),
                            task.getTitle(),
                            task.getPriority(),
                            task.getDueDate(),
                            assignee.getId(),
                            assignee.getUsername(),
                            fullName,
                            assignee.getTelegramChatID(),
                            assignee.getEmail(),
                            messageContent
                    );
                    alertDispatchService.dispatchOverdueTelegramAlert(payload);
                    if (emailAlertProperties.isDispatch()) {
                        alertDispatchService.dispatchOverdueEmailAlert(payload);
                    }
                }
            }
            // Đánh dấu ngay trong transaction hiện tại để tránh quét trùng ở chu kỳ tiếp theo
            task.setIsAlerted(true);
        }
        taskRepository.saveAll(overdueTasks);
    }
}
