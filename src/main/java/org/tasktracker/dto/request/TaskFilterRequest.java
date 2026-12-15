package org.tasktracker.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;
import org.tasktracker.model.Priority;
import org.tasktracker.model.TaskStatus;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class TaskFilterRequest {
    private TaskStatus status;
    private Priority priority;
    private Long assigneeId;
    private Long tagId;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime fromDate;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime toDate;
    private String search;
    @Min(0)
    private int page = 0;
    @Min(1) @Max(100)
    private int size = 20;
    private String sortBy = "dueDate";
    private String sortDirection = "ASC";
}
