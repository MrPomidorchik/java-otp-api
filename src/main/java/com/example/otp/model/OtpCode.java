package com.example.otp.model;

import java.time.LocalDateTime;

public class OtpCode {

    private Long id;
    private Long userId;
    private String operationId;
    private String codeHash;
    private OtpStatus status;
    private DeliveryChannel deliveryChannel;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    private LocalDateTime usedAt;

    public OtpCode() {
    }

    public OtpCode(Long id,
                   Long userId,
                   String operationId,
                   String codeHash,
                   OtpStatus status,
                   DeliveryChannel deliveryChannel,
                   LocalDateTime createdAt,
                   LocalDateTime expiresAt,
                   LocalDateTime usedAt) {
        this.id = id;
        this.userId = userId;
        this.operationId = operationId;
        this.codeHash = codeHash;
        this.status = status;
        this.deliveryChannel = deliveryChannel;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.usedAt = usedAt;
    }

    public OtpCode(Long userId,
                   String operationId,
                   String codeHash,
                   OtpStatus status,
                   DeliveryChannel deliveryChannel,
                   LocalDateTime expiresAt) {
        this.userId = userId;
        this.operationId = operationId;
        this.codeHash = codeHash;
        this.status = status;
        this.deliveryChannel = deliveryChannel;
        this.expiresAt = expiresAt;
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public String getOperationId() {
        return operationId;
    }

    public String getCodeHash() {
        return codeHash;
    }

    public OtpStatus getStatus() {
        return status;
    }

    public DeliveryChannel getDeliveryChannel() {
        return deliveryChannel;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public LocalDateTime getUsedAt() {
        return usedAt;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public void setOperationId(String operationId) {
        this.operationId = operationId;
    }

    public void setCodeHash(String codeHash) {
        this.codeHash = codeHash;
    }

    public void setStatus(OtpStatus status) {
        this.status = status;
    }

    public void setDeliveryChannel(DeliveryChannel deliveryChannel) {
        this.deliveryChannel = deliveryChannel;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    public void setUsedAt(LocalDateTime usedAt) {
        this.usedAt = usedAt;
    }
}