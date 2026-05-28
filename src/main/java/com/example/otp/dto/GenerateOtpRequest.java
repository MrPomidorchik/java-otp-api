package com.example.otp.dto;

public class GenerateOtpRequest {

    private String operationId;
    private String channel;

    public GenerateOtpRequest() {
    }

    public GenerateOtpRequest(String operationId, String channel) {
        this.operationId = operationId;
        this.channel = channel;
    }

    public String getOperationId() {
        return operationId;
    }

    public String getChannel() {
        return channel;
    }

    public void setOperationId(String operationId) {
        this.operationId = operationId;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }
}