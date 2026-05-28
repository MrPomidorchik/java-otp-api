package com.example.otp.security;

import com.example.otp.model.Role;

import java.time.Instant;

public class TokenPayload {

    private final long userId;
    private final String login;
    private final Role role;
    private final Instant expiresAt;

    public TokenPayload(long userId, String login, Role role, Instant expiresAt) {
        this.userId = userId;
        this.login = login;
        this.role = role;
        this.expiresAt = expiresAt;
    }

    public long getUserId() {
        return userId;
    }

    public String getLogin() {
        return login;
    }

    public Role getRole() {
        return role;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }
}