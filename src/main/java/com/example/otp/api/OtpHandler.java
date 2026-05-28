package com.example.otp.api;

import com.example.otp.dto.GenerateOtpRequest;
import com.example.otp.dto.ValidateOtpRequest;
import com.example.otp.model.Role;
import com.example.otp.security.AuthMiddleware;
import com.example.otp.security.TokenPayload;
import com.example.otp.service.OtpService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

public class OtpHandler implements HttpHandler {

    private static final Logger log = LoggerFactory.getLogger(OtpHandler.class);

    private final OtpService otpService;
    private final AuthMiddleware authMiddleware;

    public OtpHandler(OtpService otpService, AuthMiddleware authMiddleware) {
        this.otpService = otpService;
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
            TokenPayload payload = authMiddleware.requireRole(exchange, Role.USER);

            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();

            if ("POST".equalsIgnoreCase(method) && "/api/otp/generate".equals(path)) {
                handleGenerate(exchange, payload);
                return;
            }

            if ("POST".equalsIgnoreCase(method) && "/api/otp/validate".equals(path)) {
                handleValidate(exchange, payload);
                return;
            }

            HttpUtils.sendError(exchange, 404, "Endpoint not found");

        } catch (ApiException e) {
            HttpUtils.sendError(exchange, e.getStatusCode(), e.getMessage());

        } catch (IllegalArgumentException e) {
            HttpUtils.sendError(exchange, 400, e.getMessage());

        } catch (Exception e) {
            log.error("OTP request failed", e);
            HttpUtils.sendError(exchange, 500, "Internal server error");
        }
    }

    private void handleGenerate(HttpExchange exchange, TokenPayload payload) throws IOException {
        GenerateOtpRequest request = HttpUtils.readJson(exchange, GenerateOtpRequest.class);

        var response = otpService.generateOtp(
                payload.getUserId(),
                request
        );

        HttpUtils.sendJson(exchange, 201, response);
    }

    private void handleValidate(HttpExchange exchange, TokenPayload payload) throws IOException {
        ValidateOtpRequest request = HttpUtils.readJson(exchange, ValidateOtpRequest.class);

        var response = otpService.validateOtp(
                payload.getUserId(),
                request
        );

        HttpUtils.sendJson(exchange, 200, response);
    }
}