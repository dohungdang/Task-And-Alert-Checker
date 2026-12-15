package org.tasktracker.dto.alert;

import org.tasktracker.model.Priority;

import java.time.LocalDateTime;

public record OverdueTaskAlertPayload(
        Long taskId,
        String rootTaskId,
        String taskTitle,
        Priority priority,
        LocalDateTime dueDate,
        Long assigneeId,
        String assigneeUsername,
        String assigneeFullName,
        Long telegramChatId,
        String assigneeEmail,
        String messageContent
) {
}
