package org.tasktracker.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.tasktracker.model.Priority;
import org.tasktracker.model.TaskStatus;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class TaskResponse {
    private String title;
    private String description;
    private LocalDateTime dueDate;
    private Priority priority;
    private TaskStatus status;
    private List<String> assignees;
    private String[] tags;
    private String createdBy;
    private Boolean isAlerted;
    private String rootTaskId;
    private Integer version;
    private boolean isActive;
}
