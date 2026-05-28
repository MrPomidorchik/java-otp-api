package com.example.otp.dto;

import com.example.otp.model.User;

import java.time.LocalDateTime;

public class UserResponse {

    private Long id;
    private String login;
    private String role;
    private String email;
    private String phone;
    private String telegramChatId;
    private LocalDateTime createdAt;

    public UserResponse() {
    }

    public UserResponse(Long id,
                        String login,
                        String role,
                        String email,
                        String phone,
                        String telegramChatId,
                        LocalDateTime createdAt) {
        this.id = id;
        this.login = login;
        this.role = role;
        this.email = email;
        this.phone = phone;
        this.telegramChatId = telegramChatId;
        this.createdAt = createdAt;
    }

    public static UserResponse fromUser(User user) {
        return new UserResponse(
                user.getId(),
                user.getLogin(),
                user.getRole().name(),
                user.getEmail(),
                user.getPhone(),
                user.getTelegramChatId(),
                user.getCreatedAt()
        );
    }

    public Long getId() {
        return id;
    }

    public String getLogin() {
        return login;
    }

    public String getRole() {
        return role;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getTelegramChatId() {
        return telegramChatId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}