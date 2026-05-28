package com.example.otp.dto;

public class ValidateOtpResponse {

    private boolean valid;
    private String message;

    public ValidateOtpResponse() {
    }

    public ValidateOtpResponse(boolean valid, String message) {
        this.valid = valid;
        this.message = message;
    }

    public boolean isValid() {
        return valid;
    }

    public String getMessage() {
        return message;
    }
}