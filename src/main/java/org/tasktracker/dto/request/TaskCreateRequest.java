package org.tasktracker.dto.request;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.tasktracker.model.Priority;
import org.tasktracker.model.TaskStatus;
import org.tasktracker.model.User;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
public class TaskCreateRequest {

    @NotBlank(message = "Tiêu đề không được để trống!")
    private String title;
    private String description;
    @NotNull(message = "Ngày hết hạn không được để trống!")
    @FutureOrPresent(message = "Ngày hết hạn phải ở tương lai!")
    private LocalDateTime dueDate;
    @NotNull(message = "Mức độ ưu tiên không được để trống!")
    private Priority priority;

    private Set<Long> assigneesId = new HashSet<>();

    private Set<Long> tagsId = new HashSet<>();
    
    private TaskStatus status;
//    private String[] tags;
//    private Boolean isAlerted;
//    private String[] notifiedUsers;
//    private String[] notifiedTags;
//    private String[] notifiedPriorities;
//    private String[] notifiedStatuses;
//    private String[] notifiedDueDates;
//    private String[] notifiedCreatedBys;

}
