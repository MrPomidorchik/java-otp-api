package com.example.otp.api;

import com.example.otp.dto.LoginRequest;
import com.example.otp.dto.RegisterRequest;
import com.example.otp.service.AuthService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

public class AuthHandler implements HttpHandler {

    private static final Logger log = LoggerFactory.getLogger(AuthHandler.class);

    private final AuthService authService;

    public AuthHandler(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        HttpUtils.addCors(exchange);

        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            HttpUtils.sendNoContent(exchange);
            return;
        }

        try {
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();

            if ("POST".equalsIgnoreCase(method) && "/api/auth/register".equals(path)) {
                handleRegister(exchange);
                return;
            }

            if ("POST".equalsIgnoreCase(method) && "/api/auth/login".equals(path)) {
                handleLogin(exchange);
                return;
            }

            HttpUtils.sendError(exchange, 404, "Endpoint not found");

        } catch (IllegalArgumentException e) {
            int statusCode = e.getMessage() != null && e.getMessage().contains("already exists")
                    ? 409
                    : 400;

            HttpUtils.sendError(exchange, statusCode, e.getMessage());

        } catch (IllegalStateException e) {
            HttpUtils.sendError(exchange, 409, e.getMessage());

        } catch (Exception e) {
            log.error("Auth request failed", e);
            HttpUtils.sendError(exchange, 500, "Internal server error");
        }
    }

    private void handleRegister(HttpExchange exchange) throws IOException {
        RegisterRequest request = HttpUtils.readJson(exchange, RegisterRequest.class);
        var response = authService.register(request);

        HttpUtils.sendJson(exchange, 201, response);
    }

    private void handleLogin(HttpExchange exchange) throws IOException {
        LoginRequest request = HttpUtils.readJson(exchange, LoginRequest.class);
        var response = authService.login(request);

        HttpUtils.sendJson(exchange, 200, response);
    }
}