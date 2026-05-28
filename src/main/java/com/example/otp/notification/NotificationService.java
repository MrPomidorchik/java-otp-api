package com.example.otp.notification;

import com.example.otp.model.DeliveryChannel;
import com.example.otp.model.User;

public class NotificationService {

    public void send(DeliveryChannel channel, User user, String code, String operationId) {
        NotificationSender sender = createSender(channel);

        try {
            sender.send(user, code, operationId);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("OTP delivery was interrupted", e);
        } catch (Exception e) {
            throw new RuntimeException("Failed to deliver OTP code by channel " + channel, e);
        }
    }

    private NotificationSender createSender(DeliveryChannel channel) {
        return switch (channel) {
            case FILE -> new FileNotificationSender();
            case SMS -> new SmsNotificationSender();
            case EMAIL -> new EmailNotificationSender();
            case TELEGRAM -> new TelegramNotificationSender();
        };
    }
}