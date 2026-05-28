package com.example.otp.service;

import com.example.otp.dao.UserDao;
import com.example.otp.dto.AuthResponse;
import com.example.otp.dto.LoginRequest;
import com.example.otp.dto.RegisterRequest;
import com.example.otp.dto.UserResponse;
import com.example.otp.model.Role;
import com.example.otp.model.User;
import com.example.otp.security.PasswordHasher;
import com.example.otp.security.TokenService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserDao userDao;
    private final TokenService tokenService;

    public AuthService(UserDao userDao, TokenService tokenService) {
        this.userDao = userDao;
        this.tokenService = tokenService;
    }

    public UserResponse register(RegisterRequest request) {
        validateRegisterRequest(request);

        Role role = parseRole(request.getRole());

        if (userDao.findByLogin(request.getLogin()).isPresent()) {
            throw new IllegalArgumentException("User with this login already exists");
        }

        if (role == Role.ADMIN && userDao.existsAdmin()) {
            throw new IllegalStateException("Admin already exists");
        }

        String passwordHash = PasswordHasher.hash(request.getPassword());

        User user = new User(
                request.getLogin(),
                passwordHash,
                role,
                request.getEmail(),
                request.getPhone(),
                request.getTelegramChatId()
        );

        User createdUser = userDao.create(user);

        log.info("User registered: login={}, role={}", createdUser.getLogin(), createdUser.getRole());

        return UserResponse.fromUser(createdUser);
    }

    public AuthResponse login(LoginRequest request) {
        validateLoginRequest(request);

        User user = userDao.findByLogin(request.getLogin())
                .orElseThrow(() -> new IllegalArgumentException("Invalid login or password"));

        boolean passwordValid = PasswordHasher.verify(
                request.getPassword(),
                user.getPasswordHash()
        );

        if (!passwordValid) {
            throw new IllegalArgumentException("Invalid login or password");
        }

        String token = tokenService.generateToken(user);

        log.info("User logged in: login={}, role={}", user.getLogin(), user.getRole());

        return new AuthResponse(
                token,
                tokenService.getExpirationSeconds(),
                user.getId(),
                user.getLogin(),
                user.getRole().name()
        );
    }

    private void validateRegisterRequest(RegisterRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request body is required");
        }

        if (isBlank(request.getLogin())) {
            throw new IllegalArgumentException("Login is required");
        }

        if (isBlank(request.getPassword())) {
            throw new IllegalArgumentException("Password is required");
        }

        if (request.getPassword().length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters");
        }

        if (isBlank(request.getRole())) {
            throw new IllegalArgumentException("Role is required");
        }
    }

    private void validateLoginRequest(LoginRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request body is required");
        }

        if (isBlank(request.getLogin())) {
            throw new IllegalArgumentException("Login is required");
        }

        if (isBlank(request.getPassword())) {
            throw new IllegalArgumentException("Password is required");
        }
    }

    private Role parseRole(String rawRole) {
        try {
            return Role.valueOf(rawRole.trim().toUpperCase());
        } catch (Exception e) {
            throw new IllegalArgumentException("Role must be ADMIN or USER");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}