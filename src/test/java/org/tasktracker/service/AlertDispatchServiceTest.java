package org.tasktracker.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.tasktracker.config.EmailAlertProperties;
import org.tasktracker.dto.alert.OverdueTaskAlertPayload;
import org.tasktracker.model.AlertAuditLog;
import org.tasktracker.model.AlertChanel;
import org.tasktracker.model.AlertStatus;
import org.tasktracker.model.Priority;
import org.tasktracker.model.Task;
import org.tasktracker.model.User;
import org.tasktracker.repository.AlertAuditLogRepository;
import org.tasktracker.repository.TaskRepository;
import org.tasktracker.repository.UserRepository;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AlertDispatchServiceTest {

    @Mock
    private TelegramBotService telegramBotService;
    @Mock
    private EmailAlertService emailAlertService;
    @Mock
    private AlertAuditLogRepository alertAuditLogRepository;
    @Mock
    private TaskRepository taskRepository;
    @Mock
    private UserRepository userRepository;

    private EmailAlertProperties emailAlertProperties;
    private AlertDispatchService alertDispatchService;

    @BeforeEach
    void setUp() {
        emailAlertProperties = new EmailAlertProperties();
        alertDispatchService = new AlertDispatchService(
                telegramBotService,
                emailAlertService,
                emailAlertProperties,
                alertAuditLogRepository,
                taskRepository,
                userRepository
        );
    }

    @Test
    void dispatchOverdueTelegramAlert_savesSucceededAuditLog() {
        Task taskRef = Task.builder().id(10L).rootTaskId("TASK_10").build();
        User userRef = User.builder().id(20L).username("intern1").build();
        when(taskRepository.getReferenceById(10L)).thenReturn(taskRef);
        when(userRepository.getReferenceById(20L)).thenReturn(userRef);

        OverdueTaskAlertPayload payload = samplePayload();
        alertDispatchService.dispatchOverdueTelegramAlert(payload);

        verify(telegramBotService).sendOverdueAlert(123456789L, "Alert message");

        ArgumentCaptor<AlertAuditLog> captor = ArgumentCaptor.forClass(AlertAuditLog.class);
        verify(alertAuditLogRepository).save(captor.capture());

        AlertAuditLog saved = captor.getValue();
        assertThat(saved.getAlertTask()).isSameAs(taskRef);
        assertThat(saved.getSentToUser()).isSameAs(userRef);
        assertThat(saved.getChanelAlert()).isEqualTo(AlertChanel.TELEGRAM);
        assertThat(saved.getStatus()).isEqualTo(AlertStatus.SUCCEEDED);
        assertThat(saved.getMessageContent()).isEqualTo("Alert message");
        assertThat(saved.getErrorMessage()).isNull();
        assertThat(saved.getSentAt()).isNotNull();
    }

    @Test
    void dispatchOverdueTelegramAlert_savesFailedAuditLogAndTruncatesLongError() {
        Task taskRef = Task.builder().id(10L).rootTaskId("TASK_10").build();
        User userRef = User.builder().id(20L).username("intern1").build();
        when(taskRepository.getReferenceById(10L)).thenReturn(taskRef);
        when(userRepository.getReferenceById(20L)).thenReturn(userRef);

        String longError = "X".repeat(300);
        doThrow(new IllegalStateException(longError))
                .when(telegramBotService).sendOverdueAlert(123456789L, "Alert message");

        alertDispatchService.dispatchOverdueTelegramAlert(samplePayload());

        ArgumentCaptor<AlertAuditLog> captor = ArgumentCaptor.forClass(AlertAuditLog.class);
        verify(alertAuditLogRepository).save(captor.capture());

        AlertAuditLog saved = captor.getValue();
        assertThat(saved.getStatus()).isEqualTo(AlertStatus.FAILED);
        assertThat(saved.getErrorMessage()).hasSize(250);
    }

    @Test
    void dispatchOverdueEmailAlert_savesSucceededAuditLog() {
        Task taskRef = Task.builder().id(10L).rootTaskId("TASK_10").build();
        User userRef = User.builder().id(20L).username("intern1").build();
        when(taskRepository.getReferenceById(10L)).thenReturn(taskRef);
        when(userRepository.getReferenceById(20L)).thenReturn(userRef);

        alertDispatchService.dispatchOverdueEmailAlert(samplePayload());

        verify(emailAlertService).sendOverdueAlert(eq("intern1@example.com"), anyString(), eq("Alert message"));

        ArgumentCaptor<AlertAuditLog> captor = ArgumentCaptor.forClass(AlertAuditLog.class);
        verify(alertAuditLogRepository).save(captor.capture());

        AlertAuditLog saved = captor.getValue();
        assertThat(saved.getChanelAlert()).isEqualTo(AlertChanel.EMAIL);
        assertThat(saved.getStatus()).isEqualTo(AlertStatus.SUCCEEDED);
    }

    private OverdueTaskAlertPayload samplePayload() {
        return new OverdueTaskAlertPayload(
                10L,
                "TASK_10",
                "Demo Task",
                Priority.HIGH,
                LocalDateTime.of(2026, 12, 15, 10, 0),
                20L,
                "intern1",
                "Nguyen Van A",
                123456789L,
                "intern1@example.com",
                "Alert message"
        );
    }
}
