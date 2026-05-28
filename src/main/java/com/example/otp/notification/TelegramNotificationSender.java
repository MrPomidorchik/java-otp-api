package com.example.otp.notification;

import com.example.otp.config.AppConfig;
import com.example.otp.model.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;

public class TelegramNotificationSender implements NotificationSender {

    private static final Logger log = LoggerFactory.getLogger(TelegramNotificationSender.class);

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void send(User user, String code, String operationId) throws Exception {
        String botToken = AppConfig.get("TELEGRAM_BOT_TOKEN");

        if (isBlank(botToken)) {
            throw new IllegalStateException("TELEGRAM_BOT_TOKEN is not configured");
        }

        if (isBlank(user.getTelegramChatId())) {
            throw new IllegalArgumentException("User telegramChatId is required for TELEGRAM delivery");
        }

        String message = String.format(
                "Your OTP code for operation %s is: %s",
                operationId,
                code
        );

        String requestBody = objectMapper.writeValueAsString(Map.of(
                "chat_id", user.getTelegramChatId(),
                "text", message
        ));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.telegram.org/bot" + botToken + "/sendMessage"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new RuntimeException("Telegram API error: " + response.body());
        }

        log.info(
                "OTP sent by Telegram to user={}, telegramChatId={}",
                user.getLogin(),
                user.getTelegramChatId()
        );
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}