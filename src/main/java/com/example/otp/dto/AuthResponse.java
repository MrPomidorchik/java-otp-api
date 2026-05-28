package com.example.otp.dto;

public class AuthResponse {

    private String token;
    private long expiresIn;
    private Long userId;
    private String login;
    private String role;

    public AuthResponse() {
    }

    public AuthResponse(String token,
                        long expiresIn,
                        Long userId,
                        String login,
                        String role) {
        this.token = token;
        this.expiresIn = expiresIn;
        this.userId = userId;
        this.login = login;
        this.role = role;
    }

    public String getToken() {
        return token;
    }

    public long getExpiresIn() {
        return expiresIn;
    }

    public Long getUserId() {
        return userId;
    }

    public String getLogin() {
        return login;
    }

    public String getRole() {
        return role;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public void setExpiresIn(long expiresIn) {
        this.expiresIn = expiresIn;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public void setRole(String role) {
        this.role = role;
    }
}