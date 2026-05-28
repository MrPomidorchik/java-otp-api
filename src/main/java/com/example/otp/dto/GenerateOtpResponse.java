package com.example.otp.dto;

import java.time.LocalDateTime;

public class GenerateOtpResponse {

    private String operationId;
    private String channel;
    private String status;
    private LocalDateTime expiresAt;

    public GenerateOtpResponse() {
    }

    public GenerateOtpResponse(String operationId,
                               String channel,
                               String status,
                               LocalDateTime expiresAt) {
        this.operationId = operationId;
        this.channel = channel;
        this.status = status;
        this.expiresAt = expiresAt;
    }

    public String getOperationId() {
        return operationId;
    }

    public String getChannel() {
        return channel;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }
}