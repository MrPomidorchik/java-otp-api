package com.example.otp.security;

import com.example.otp.api.ApiException;
import com.example.otp.model.Role;
import com.sun.net.httpserver.HttpExchange;

import java.util.List;

public class AuthMiddleware {

    private final TokenService tokenService;

    public AuthMiddleware(TokenService tokenService) {
        this.tokenService = tokenService;
    }

    public TokenPayload requireAuth(HttpExchange exchange) {
        String token = extractBearerToken(exchange);

        try {
            return tokenService.parseToken(token);
        } catch (Exception e) {
            throw new ApiException(401, "Invalid or expired token");
        }
    }

    public TokenPayload requireRole(HttpExchange exchange, Role requiredRole) {
        TokenPayload payload = requireAuth(exchange);

        if (payload.getRole() != requiredRole) {
            throw new ApiException(403, "Access denied");
        }

        return payload;
    }

    public TokenPayload requireAnyRole(HttpExchange exchange, Role... roles) {
        TokenPayload payload = requireAuth(exchange);

        List<Role> allowedRoles = List.of(roles);

        if (!allowedRoles.contains(payload.getRole())) {
            throw new ApiException(403, "Access denied");
        }

        return payload;
    }

    private String extractBearerToken(HttpExchange exchange) {
        String authorizationHeader = exchange.getRequestHeaders().getFirst("Authorization");

        if (authorizationHeader == null || authorizationHeader.isBlank()) {
            throw new ApiException(401, "Authorization header is required");
        }

        if (!authorizationHeader.startsWith("Bearer ")) {
            throw new ApiException(401, "Authorization header must start with Bearer");
        }

        String token = authorizationHeader.substring("Bearer ".length()).trim();

        if (token.isBlank()) {
            throw new ApiException(401, "Token is required");
        }

        return token;
    }
}