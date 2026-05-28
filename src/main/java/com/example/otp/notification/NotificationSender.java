package com.example.otp.notification;

import com.example.otp.model.User;

public interface NotificationSender {

    void send(User user, String code, String operationId) throws Exception;
}