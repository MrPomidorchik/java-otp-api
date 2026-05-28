package com.example.otp.model;

import java.time.LocalDateTime;

public class OtpConfig {

    private Short id;
    private int codeLength;
    private int lifetimeSeconds;
    private LocalDateTime updatedAt;

    public OtpConfig() {
    }

    public OtpConfig(Short id, int codeLength, int lifetimeSeconds, LocalDateTime updatedAt) {
        this.id = id;
        this.codeLength = codeLength;
        this.lifetimeSeconds = lifetimeSeconds;
        this.updatedAt = updatedAt;
    }

    public Short getId() {
        return id;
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

    public void setId(Short id) {
        this.id = id;
    }

    public void setCodeLength(int codeLength) {
        this.codeLength = codeLength;
    }

    public void setLifetimeSeconds(int lifetimeSeconds) {
        this.lifetimeSeconds = lifetimeSeconds;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}