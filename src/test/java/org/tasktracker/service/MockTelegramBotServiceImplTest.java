package org.tasktracker.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MockTelegramBotServiceImplTest {

    private final MockTelegramBotServiceImpl service = new MockTelegramBotServiceImpl();

    @Test
    void sendOverdueAlert_succeedsForValidChatIdAndMessage() {
        assertThatCode(() -> service.sendOverdueAlert(123456789L, "Test alert"))
                .doesNotThrowAnyException();
        assertThatCode(() -> service.sendOverdueAlert(-100999999L, "Group alert"))
                .doesNotThrowAnyException();
    }

    @Test
    void sendOverdueAlert_throwsForInvalidInput() {
        assertThatThrownBy(() -> service.sendOverdueAlert(null, "Test"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.sendOverdueAlert(0L, "Test"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.sendOverdueAlert(123L, " "))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
