package com.example.otp.dto;

public class OtpConfigRequest {

    private int codeLength;
    private int lifetimeSeconds;

    public OtpConfigRequest() {
    }

    public OtpConfigRequest(int codeLength, int lifetimeSeconds) {
        this.codeLength = codeLength;
        this.lifetimeSeconds = lifetimeSeconds;
    }

    public int getCodeLength() {
        return codeLength;
    }

    public int getLifetimeSeconds() {
        return lifetimeSeconds;
    }

    public void setCodeLength(int codeLength) {
        this.codeLength = codeLength;
    }

    public void setLifetimeSeconds(int lifetimeSeconds) {
        this.lifetimeSeconds = lifetimeSeconds;
    }
}