package org.tasktracker.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.tasktracker.config.TelegramBotProperties;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class TelegramApiBotServiceImplTest {

    private static final String TEST_TOKEN = "123456:ABC-DEF-test-token";

    private TelegramBotProperties properties;
    private MockRestServiceServer mockServer;
    private TelegramApiBotServiceImpl service;

    @BeforeEach
    void setUp() {
        properties = new TelegramBotProperties();
        properties.setEnabled(true);
        properties.setBotToken(TEST_TOKEN);
        properties.setApiBaseUrl("https://api.telegram.org/");

        RestClient.Builder builder = RestClient.builder();
        mockServer = MockRestServiceServer.bindTo(builder).build();
        service = new TelegramApiBotServiceImpl(properties, builder.build(), new ObjectMapper());
    }

    @Test
    void sendOverdueAlert_sendsPostRequestToTelegramSendMessageEndpoint() {
        mockServer.expect(requestTo("https://api.telegram.org/bot" + TEST_TOKEN + "/sendMessage"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.chat_id").value(987654321L))
                .andExpect(jsonPath("$.text").value("[CẢNH BÁO TASK] Overdue"))
                .andRespond(withSuccess("{\"ok\":true,\"result\":{\"message_id\":42}}", MediaType.APPLICATION_JSON));

        service.sendOverdueAlert(987654321L, "[CẢNH BÁO TASK] Overdue");

        mockServer.verify();
    }

    @Test
    void sendOverdueAlert_supportsNegativeGroupChatId() {
        mockServer.expect(requestTo("https://api.telegram.org/bot" + TEST_TOKEN + "/sendMessage"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.chat_id").value(-1001234567890L))
                .andExpect(jsonPath("$.text").value("Group alert"))
                .andRespond(withSuccess("{\"ok\":true,\"result\":{\"message_id\":77}}", MediaType.APPLICATION_JSON));

        service.sendOverdueAlert(-1001234567890L, "Group alert");

        mockServer.verify();
    }

    @Test
    void sendOverdueAlert_throwsWhenChatIdIsNullOrZero() {
        assertThatThrownBy(() -> service.sendOverdueAlert(null, "msg"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.sendOverdueAlert(0L, "msg"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void sendOverdueAlert_throwsWhenMessageContentIsBlank() {
        assertThatThrownBy(() -> service.sendOverdueAlert(123L, "   "))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void sendOverdueAlert_throwsWhenBotTokenIsMissing() {
        properties.setBotToken("  ");

        assertThatThrownBy(() -> service.sendOverdueAlert(123L, "msg"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("bot-token");
    }

    @Test
    void sendOverdueAlert_throwsOnTelegramHttpErrorAndRedactsToken() {
        mockServer.expect(requestTo("https://api.telegram.org/bot" + TEST_TOKEN + "/sendMessage"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.BAD_REQUEST)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"ok\":false,\"error_code\":400,\"description\":\"Bad Request: chat not found\"}"));

        assertThatThrownBy(() -> service.sendOverdueAlert(123L, "msg"))
                .isInstanceOf(IllegalStateException.class)
                .satisfies(ex -> {
                    assertThat(ex.getMessage()).contains("400");
                    assertThat(ex.getMessage()).contains("chat not found");
                    assertThat(ex.getMessage()).doesNotContain(TEST_TOKEN);
                });

        mockServer.verify();
    }

    @Test
    void sendOverdueAlert_throwsWhenResponseHasOkFalse() {
        mockServer.expect(requestTo("https://api.telegram.org/bot" + TEST_TOKEN + "/sendMessage"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("{\"ok\":false,\"error_code\":403,\"description\":\"Forbidden: bot was blocked by the user\"}",
                        MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> service.sendOverdueAlert(123L, "msg"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("403")
                .hasMessageContaining("bot was blocked by the user");

        mockServer.verify();
    }

    @Test
    void sendOverdueAlert_redactsTokenOnTransportFailure() {
        mockServer.expect(requestTo("https://api.telegram.org/bot" + TEST_TOKEN + "/sendMessage"))
                .andRespond(request -> {
                    throw new RestClientException("I/O error on POST request for \"https://api.telegram.org/bot" + TEST_TOKEN + "/sendMessage\": Connection timed out");
                });

        assertThatThrownBy(() -> service.sendOverdueAlert(123L, "msg"))
                .isInstanceOf(IllegalStateException.class)
                .satisfies(ex -> {
                    assertThat(ex.getMessage()).doesNotContain(TEST_TOKEN);
                    assertThat(ex.getMessage()).contains("[REDACTED]");
                });
    }
}
