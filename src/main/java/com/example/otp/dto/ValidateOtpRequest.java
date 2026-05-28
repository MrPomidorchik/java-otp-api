package com.example.otp.dto;

public class ValidateOtpRequest {

    private String operationId;
    private String code;

    public ValidateOtpRequest() {
    }

    public ValidateOtpRequest(String operationId, String code) {
        this.operationId = operationId;
        this.code = code;
    }

    public String getOperationId() {
        return operationId;
    }

    public String getCode() {
        return code;
    }

    public void setOperationId(String operationId) {
        this.operationId = operationId;
    }

    public void setCode(String code) {
        this.code = code;
    }
}