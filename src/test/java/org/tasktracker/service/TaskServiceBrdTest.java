package org.tasktracker.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.tasktracker.dto.request.TaskCreateRequest;
import org.tasktracker.dto.response.TaskResponse;
import org.tasktracker.exceptions.AppExceptions;
import org.tasktracker.model.Priority;
import org.tasktracker.model.Tag;
import org.tasktracker.model.Task;
import org.tasktracker.model.TaskStatus;
import org.tasktracker.repository.TagRepository;
import org.tasktracker.repository.TaskRepository;
import org.tasktracker.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceBrdTest {

    @Mock
    private TaskRepository taskRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private TagRepository tagRepository;

    @InjectMocks
    private TaskService taskService;

    @Test
    void updateTaskStatus_marksIsAlertedTrueWhenDoneOrCancelled() {
        Task task = Task.builder()
                .id(1L)
                .rootTaskId("TASK_1")
                .title("Test")
                .status(TaskStatus.IN_PROGRESS)
                .priority(Priority.HIGH)
                .isActive(true)
                .isAlerted(false)
                .build();

        when(taskRepository.findByRootTaskIdAndIsActiveTrue("TASK_1")).thenReturn(Optional.of(task));
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        TaskResponse doneResponse = taskService.updateTaskStatus("TASK_1", "DONE");
        assertThat(doneResponse.getStatus()).isEqualTo(TaskStatus.DONE);
        assertThat(doneResponse.getIsAlerted()).isTrue();
        assertThat(task.getIsAlerted()).isTrue();

        task.setIsAlerted(false);
        TaskResponse cancelledResponse = taskService.updateTaskStatus("TASK_1", "CANCELLED");
        assertThat(cancelledResponse.getStatus()).isEqualTo(TaskStatus.CANCELLED);
        assertThat(cancelledResponse.getIsAlerted()).isTrue();
        assertThat(task.getIsAlerted()).isTrue();
    }

    @Test
    void updateTaskStatus_throwsBadRequestWithAllValidStatuses() {
        Task task = Task.builder().id(1L).rootTaskId("TASK_1").build();
        when(taskRepository.findByRootTaskIdAndIsActiveTrue("TASK_1")).thenReturn(Optional.of(task));

        assertThatThrownBy(() -> taskService.updateTaskStatus("TASK_1", "INVALID"))
                .isInstanceOf(AppExceptions.BadRequestException.class)
                .hasMessageContaining("CANCELLED");
    }

    @Test
    void createTask_attachesTagsAndMapsTagNames() {
        Tag backend = Tag.builder().id(1L).name("Backend").build();
        Tag urgent = Tag.builder().id(2L).name("Alert").build();

        TaskCreateRequest request = new TaskCreateRequest();
        request.setTitle("Implement Tags");
        request.setDescription("Desc");
        request.setDueDate(LocalDateTime.now().plusDays(2));
        request.setPriority(Priority.HIGH);
        request.setTagsId(Set.of(1L, 2L));

        when(tagRepository.findAllById(Set.of(1L, 2L))).thenReturn(List.of(backend, urgent));
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> {
            Task t = inv.getArgument(0);
            t.setId(99L);
            return t;
        });

        TaskResponse response = taskService.createTask(request);

        assertThat(response.getRootTaskId()).isEqualTo("TASK_99");
        assertThat(response.getTags()).containsExactly("Alert", "Backend");
    }
}
