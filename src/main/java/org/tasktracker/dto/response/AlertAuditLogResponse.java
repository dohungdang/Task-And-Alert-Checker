package org.tasktracker.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.tasktracker.model.AlertChanel;
import org.tasktracker.model.AlertStatus;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AlertAuditLogResponse {
    private Long id;
    private String rootTaskId;
    private String taskTitle;
    private String sentToUsername;
    private LocalDateTime sentAt;
    private AlertChanel channel;
    private AlertStatus status;
    private String messageContent;
    private String errorMessage;
    private String sentToEmail;
    private String sentToTelegramId;
}
