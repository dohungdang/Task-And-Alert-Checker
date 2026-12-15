package org.tasktracker.service;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.tasktracker.config.TelegramBotProperties;

import java.net.URI;

@Service
@ConditionalOnProperty(prefix = "alert.telegram", name = "enabled", havingValue = "true")
public class TelegramApiBotServiceImpl implements TelegramBotService {

    private static final Logger log = LoggerFactory.getLogger(TelegramApiBotServiceImpl.class);

    private final TelegramBotProperties telegramBotProperties;
    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    @Autowired
    public TelegramApiBotServiceImpl(
            TelegramBotProperties telegramBotProperties,
            ObjectProvider<RestClient.Builder> restClientBuilderProvider,
            ObjectProvider<ObjectMapper> objectMapperProvider
    ) {
        this(
                telegramBotProperties,
                buildRestClient(
                        telegramBotProperties,
                        restClientBuilderProvider.getIfAvailable(RestClient::builder)
                ),
                objectMapperProvider.getIfAvailable(ObjectMapper::new)
        );
    }

    TelegramApiBotServiceImpl(
            TelegramBotProperties telegramBotProperties,
            RestClient restClient,
            ObjectMapper objectMapper
    ) {
        this.telegramBotProperties = telegramBotProperties;
        this.restClient = restClient;
        this.objectMapper = objectMapper;
    }

    private static RestClient buildRestClient(
            TelegramBotProperties properties,
            RestClient.Builder builder
    ) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Math.max(100, properties.getConnectTimeoutMs()));
        requestFactory.setReadTimeout(Math.max(100, properties.getReadTimeoutMs()));
        return builder.requestFactory(requestFactory).build();
    }

    @Override
    public void sendOverdueAlert(Long telegramChatId, String messageContent) {
        if (telegramChatId == null || telegramChatId == 0) {
            throw new IllegalArgumentException("Telegram Chat ID không hợp lệ: " + telegramChatId);
        }
        if (messageContent == null || messageContent.isBlank()) {
            throw new IllegalArgumentException("Nội dung cảnh báo Telegram không được để trống");
        }

        String botToken = telegramBotProperties.getBotToken();
        if (botToken == null || botToken.isBlank()) {
            throw new IllegalStateException("Chưa cấu hình alert.telegram.bot-token");
        }

        String rawBaseUrl = telegramBotProperties.getApiBaseUrl();
        if (rawBaseUrl == null || rawBaseUrl.isBlank()) {
            throw new IllegalStateException("Chưa cấu hình alert.telegram.api-base-url");
        }

        String baseUrl = rawBaseUrl.trim().replaceAll("/+$", "");
        String trimmedToken = botToken.trim();
        URI endpoint = URI.create(baseUrl + "/bot" + trimmedToken + "/sendMessage");

        TelegramSendMessageRequest requestBody = new TelegramSendMessageRequest(telegramChatId, messageContent);

        try {
            TelegramSendMessageResponse response = restClient.post()
                    .uri(endpoint)
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                    .body(TelegramSendMessageResponse.class);

            if (response == null || !response.ok()) {
                String details = formatTelegramError(response);
                throw new IllegalStateException("Telegram Bot API từ chối gửi tin nhắn: " + details);
            }

            Long messageId = response.result() != null ? response.result().messageId() : null;
            log.info("Đã gửi cảnh báo Telegram thành công tới chatId={}, messageId={}", telegramChatId, messageId);
        } catch (RestClientResponseException ex) {
            String errorDetail = extractApiErrorDetail(ex, trimmedToken);
            throw new IllegalStateException(
                    "Telegram Bot API trả về lỗi HTTP " + ex.getStatusCode().value() + ": " + errorDetail
            );
        } catch (RestClientException ex) {
            throw new IllegalStateException(
                    "Không thể kết nối tới Telegram Bot API: " + redactToken(ex.getMessage(), trimmedToken)
            );
        }
    }

    private String extractApiErrorDetail(RestClientResponseException ex, String botToken) {
        String body = ex.getResponseBodyAsString();
        if (!body.isBlank()) {
            try {
                TelegramSendMessageResponse errorResponse = objectMapper.readValue(body, TelegramSendMessageResponse.class);
                if (errorResponse != null && (errorResponse.description() != null || errorResponse.errorCode() != null)) {
                    return redactToken(formatTelegramError(errorResponse), botToken);
                }
            } catch (Exception ignored) {
                // Fallback to raw response body below when response is not standard Telegram JSON
            }
            return redactToken(body, botToken);
        }
        return redactToken(ex.getStatusText(), botToken);
    }

    private String formatTelegramError(TelegramSendMessageResponse response) {
        if (response == null) {
            return "Phản hồi rỗng từ Telegram Bot API";
        }
        String description = response.description() != null ? response.description() : "Không rõ nguyên nhân";
        if (response.errorCode() != null) {
            return "error_code=" + response.errorCode() + ", description=" + description;
        }
        return description;
    }

    private String redactToken(String text, String botToken) {
        if (text == null || text.isBlank()) {
            return "Không có chi tiết lỗi";
        }
        if (botToken == null || botToken.isBlank()) {
            return text;
        }
        return text.replace(botToken, "[REDACTED]");
    }

    private record TelegramSendMessageRequest(
            @JsonProperty("chat_id") Long chatId,
            @JsonProperty("text") String text
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record TelegramSendMessageResponse(
            boolean ok,
            @JsonProperty("error_code") Integer errorCode,
            String description,
            TelegramMessageResult result
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record TelegramMessageResult(
            @JsonProperty("message_id") Long messageId
    ) {
    }
}
