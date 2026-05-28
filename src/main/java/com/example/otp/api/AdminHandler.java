package com.example.otp.api;

import com.example.otp.dto.OtpConfigRequest;
import com.example.otp.model.Role;
import com.example.otp.security.AuthMiddleware;
import com.example.otp.service.AdminService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Map;

public class AdminHandler implements HttpHandler {

    private static final Logger log = LoggerFactory.getLogger(AdminHandler.class);

    private final AdminService adminService;
    private final AuthMiddleware authMiddleware;

    public AdminHandler(AdminService adminService, AuthMiddleware authMiddleware) {
        this.adminService = adminService;
        this.authMiddleware = authMiddleware;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        HttpUtils.addCors(exchange);

        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            HttpUtils.sendNoContent(exchange);
            return;
        }

        try {
            authMiddleware.requireRole(exchange, Role.ADMIN);

            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();

            if ("GET".equalsIgnoreCase(method) && "/api/admin/otp-config".equals(path)) {
                handleGetOtpConfig(exchange);
                return;
            }

            if ("PUT".equalsIgnoreCase(method) && "/api/admin/otp-config".equals(path)) {
                handleUpdateOtpConfig(exchange);
                return;
            }

            if ("GET".equalsIgnoreCase(method) && "/api/admin/users".equals(path)) {
                handleGetUsers(exchange);
                return;
            }

            if ("DELETE".equalsIgnoreCase(method) && path.startsWith("/api/admin/users/")) {
                handleDeleteUser(exchange, path);
                return;
            }

            HttpUtils.sendError(exchange, 404, "Endpoint not found");

        } catch (ApiException e) {
            HttpUtils.sendError(exchange, e.getStatusCode(), e.getMessage());

        } catch (IllegalArgumentException e) {
            HttpUtils.sendError(exchange, 400, e.getMessage());

        } catch (Exception e) {
            log.error("Admin request failed", e);
            HttpUtils.sendError(exchange, 500, "Internal server error");
        }
    }

    private void handleGetOtpConfig(HttpExchange exchange) throws IOException {
        var response = adminService.getOtpConfig();
        HttpUtils.sendJson(exchange, 200, response);
    }

    private void handleUpdateOtpConfig(HttpExchange exchange) throws IOException {
        OtpConfigRequest request = HttpUtils.readJson(exchange, OtpConfigRequest.class);
        var response = adminService.updateOtpConfig(request);

        HttpUtils.sendJson(exchange, 200, response);
    }

    private void handleGetUsers(HttpExchange exchange) throws IOException {
        var response = adminService.getAllUsers();
        HttpUtils.sendJson(exchange, 200, response);
    }

    private void handleDeleteUser(HttpExchange exchange, String path) throws IOException {
        long userId = extractUserId(path);

        adminService.deleteUser(userId);

        HttpUtils.sendJson(exchange, 200, Map.of(
                "success", true,
                "message", "User deleted"
        ));
    }

    private long extractUserId(String path) {
        String prefix = "/api/admin/users/";
        String rawId = path.substring(prefix.length());

        if (rawId.isBlank()) {
            throw new IllegalArgumentException("User id is required");
        }

        try {
            return Long.parseLong(rawId);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid user id");
        }
    }
}