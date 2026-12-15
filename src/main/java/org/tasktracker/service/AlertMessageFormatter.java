package org.tasktracker.service;

import org.springframework.stereotype.Component;
import org.tasktracker.model.Task;
import org.tasktracker.model.User;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class AlertMessageFormatter {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public String formatOverdueMessage(Task task, User assignee, LocalDateTime now) {
        String assigneeName = buildFullName(assignee);
        String overdueText = formatDuration(task.getDueDate(), now);
        String dueDateStr = task.getDueDate() != null ? task.getDueDate().format(DATE_TIME_FORMATTER) : "N/A";

        return String.format(
                "[CẢNH BÁO TASK] %s (%s)%n" +
                        "- Người thực hiện: %s%n" +
                        "- Mức độ ưu tiên: %s%n" +
                        "- Hạn hoàn thành: %s%n" +
                        "- Tình trạng thời gian: %s%n" +
                        "- Vui lòng kiểm tra và cập nhật trạng thái công việc trên hệ thống.",
                task.getTitle(),
                task.getRootTaskId(),
                assigneeName,
                task.getPriority(),
                dueDateStr,
                overdueText
        );
    }

    private String buildFullName(User user) {
        if (user == null) {
            return "Unknown";
        }
        String last = user.getLastName() != null ? user.getLastName().trim() : "";
        String first = user.getFirstName() != null ? user.getFirstName().trim() : "";
        String fullName = (last + " " + first).trim();
        return fullName.isEmpty() ? user.getUsername() : fullName + " (" + user.getUsername() + ")";
    }

    private String formatDuration(LocalDateTime dueDate, LocalDateTime now) {
        if (dueDate == null || now == null) {
            return "Chưa xác định";
        }
        Duration duration = Duration.between(dueDate, now);
        if (duration.isNegative()) {
            Duration remaining = duration.abs();
            return "Còn " + remaining.toHours() + " giờ " + remaining.toMinutesPart() + " phút nữa đến hạn";
        }
        long days = duration.toDays();
        long hours = duration.toHoursPart();
        long minutes = duration.toMinutesPart();
        if (days > 0) {
            return "Đã trễ " + days + " ngày " + hours + " giờ " + minutes + " phút";
        }
        return "Đã trễ " + hours + " giờ " + minutes + " phút";
    }
}
