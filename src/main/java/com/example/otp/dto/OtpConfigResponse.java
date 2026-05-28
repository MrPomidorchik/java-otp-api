package com.example.otp.dto;

import com.example.otp.model.OtpConfig;

import java.time.LocalDateTime;

public class OtpConfigResponse {

    private int codeLength;
    private int lifetimeSeconds;
    private LocalDateTime updatedAt;

    public OtpConfigResponse() {
    }

    public OtpConfigResponse(int codeLength, int lifetimeSeconds, LocalDateTime updatedAt) {
        this.codeLength = codeLength;
        this.lifetimeSeconds = lifetimeSeconds;
        this.updatedAt = updatedAt;
    }

    public static OtpConfigResponse fromConfig(OtpConfig config) {
        return new OtpConfigResponse(
                config.getCodeLength(),
                config.getLifetimeSeconds(),
                config.getUpdatedAt()
        );
    }

    public int getCodeLength() {
        return codeLength;
    }

    public int getLifetimeSeconds() {
        return lifetimeSeconds;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}