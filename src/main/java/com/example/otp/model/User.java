package com.example.otp.model;

import java.time.LocalDateTime;

public class User {

    private Long id;
    private String login;
    private String passwordHash;
    private Role role;
    private String email;
    private String phone;
    private String telegramChatId;
    private LocalDateTime createdAt;

    public User() {
    }

    public User(Long id,
                String login,
                String passwordHash,
                Role role,
                String email,
                String phone,
                String telegramChatId,
                LocalDateTime createdAt) {
        this.id = id;
        this.login = login;
        this.passwordHash = passwordHash;
        this.role = role;
        this.email = email;
        this.phone = phone;
        this.telegramChatId = telegramChatId;
        this.createdAt = createdAt;
    }

    public User(String login,
                String passwordHash,
                Role role,
                String email,
                String phone,
                String telegramChatId) {
        this.login = login;
        this.passwordHash = passwordHash;
        this.role = role;
        this.email = email;
        this.phone = phone;
        this.telegramChatId = telegramChatId;
    }

    public Long getId() {
        return id;
    }

    public String getLogin() {
        return login;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public Role getRole() {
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

    public void setId(Long id) {
        this.id = id;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setTelegramChatId(String telegramChatId) {
        this.telegramChatId = telegramChatId;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}