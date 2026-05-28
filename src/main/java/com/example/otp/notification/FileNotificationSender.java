package com.example.otp.notification;

import com.example.otp.config.AppConfig;
import com.example.otp.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;

public class FileNotificationSender implements NotificationSender {

    private static final Logger log = LoggerFactory.getLogger(FileNotificationSender.class);

    @Override
    public void send(User user, String code, String operationId) throws Exception {
        Path filePath = getFilePath();

        if (filePath.getParent() != null) {
            Files.createDirectories(filePath.getParent());
        }

        String line = String.format(
                "[%s] USER=%s | OPERATION=%s | OTP=%s%n",
                LocalDateTime.now(),
                user.getLogin(),
                operationId,
                code
        );

        Files.writeString(
                filePath,
                line,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
        );

        log.info("OTP saved to file for user={}, operationId={}, path={}",
                user.getLogin(),
                operationId,
                filePath
        );
    }

    private Path getFilePath() {
        String configuredPath = AppConfig.get("FILE_OTP_PATH");

        if (configuredPath == null || configuredPath.isBlank()) {
            return Path.of("otp_codes.txt");
        }

        return Path.of(configuredPath);
    }
}