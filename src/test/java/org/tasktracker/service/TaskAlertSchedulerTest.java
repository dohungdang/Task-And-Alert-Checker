package org.tasktracker.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.tasktracker.config.EmailAlertProperties;
import org.tasktracker.dto.alert.OverdueTaskAlertPayload;
import org.tasktracker.model.Priority;
import org.tasktracker.model.Task;
import org.tasktracker.model.TaskStatus;
import org.tasktracker.model.User;
import org.tasktracker.repository.TaskRepository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskAlertSchedulerTest {

    @Mock
    private TaskRepository taskRepository;
    @Mock
    private AlertMessageFormatter alertMessageFormatter;
    @Mock
    private AlertDispatchService alertDispatchService;
    @Mock
    private EmailAlertProperties emailAlertProperties;

    @InjectMocks
    private TaskAlertScheduler scheduler;

    private Task overdueTask;

    @BeforeEach
    void setUp() {
        User assignee = User.builder()
                .id(1L)
                .firstName("A")
                .lastName("Nguyen")
                .username("intern1")
                .email("intern1@example.com")
                .telegramChatID(123456789L)
                .build();

        overdueTask = Task.builder()
                .id(5L)
                .rootTaskId("TASK_5")
                .title("Overdue task")
                .priority(Priority.CRITICAL)
                .status(TaskStatus.IN_PROGRESS)
                .dueDate(LocalDateTime.now().minusHours(2))
                .isActive(true)
                .isAlerted(false)
                .assignees(Set.of(assignee))
                .build();
    }

    @Test
    @SuppressWarnings("unchecked")
    void checkAndSendTaskAlerts_excludesDoneAndCancelledAndMarksAlerted() {
        when(taskRepository.findOverdueTasksForAlert(any(Collection.class), any(LocalDateTime.class)))
                .thenReturn(List.of(overdueTask));
        when(alertMessageFormatter.formatOverdueMessage(eq(overdueTask), any(User.class), any(LocalDateTime.class)))
                .thenReturn("Formatted alert");
        when(emailAlertProperties.isDispatch()).thenReturn(false);

        scheduler.checkAndSendTaskAlerts();

        ArgumentCaptor<Collection<TaskStatus>> statusCaptor = ArgumentCaptor.forClass(Collection.class);
        verify(taskRepository).findOverdueTasksForAlert(statusCaptor.capture(), any(LocalDateTime.class));
        assertThat(statusCaptor.getValue()).containsExactlyInAnyOrder(TaskStatus.DONE, TaskStatus.CANCELLED);

        verify(alertDispatchService).dispatchOverdueTelegramAlert(any(OverdueTaskAlertPayload.class));
        verify(alertDispatchService, never()).dispatchOverdueEmailAlert(any(OverdueTaskAlertPayload.class));
        assertThat(overdueTask.getIsAlerted()).isTrue();
        verify(taskRepository).saveAll(List.of(overdueTask));
    }

    @Test
    @SuppressWarnings("unchecked")
    void checkAndSendTaskAlerts_dispatchesEmailWhenEnabled() {
        when(taskRepository.findOverdueTasksForAlert(any(Collection.class), any(LocalDateTime.class)))
                .thenReturn(List.of(overdueTask));
        when(alertMessageFormatter.formatOverdueMessage(eq(overdueTask), any(User.class), any(LocalDateTime.class)))
                .thenReturn("Formatted alert");
        when(emailAlertProperties.isDispatch()).thenReturn(true);

        scheduler.checkAndSendTaskAlerts();

        verify(alertDispatchService).dispatchOverdueTelegramAlert(any(OverdueTaskAlertPayload.class));
        verify(alertDispatchService).dispatchOverdueEmailAlert(any(OverdueTaskAlertPayload.class));
    }
}
