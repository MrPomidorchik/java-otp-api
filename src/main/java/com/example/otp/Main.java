package com.example.otp;

import com.example.otp.api.AdminHandler;
import com.example.otp.api.AuthHandler;
import com.example.otp.api.OtpHandler;
import com.example.otp.config.AppConfig;
import com.example.otp.config.MigrationRunner;
import com.example.otp.dao.JdbcOtpCodeDao;
import com.example.otp.dao.JdbcOtpConfigDao;
import com.example.otp.dao.JdbcUserDao;
import com.example.otp.dao.OtpCodeDao;
import com.example.otp.dao.OtpConfigDao;
import com.example.otp.dao.UserDao;
import com.example.otp.notification.NotificationService;
import com.example.otp.security.AuthMiddleware;
import com.example.otp.security.TokenService;
import com.example.otp.service.AdminService;
import com.example.otp.service.AuthService;
import com.example.otp.service.OtpExpirationService;
import com.example.otp.service.OtpService;
import com.sun.net.httpserver.HttpServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.InetSocketAddress;

public class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        try {
            log.info("Starting OTP Service...");

            MigrationRunner.runMigrations();

            UserDao userDao = new JdbcUserDao();
            OtpConfigDao otpConfigDao = new JdbcOtpConfigDao();
            OtpCodeDao otpCodeDao = new JdbcOtpCodeDao();

            TokenService tokenService = new TokenService();
            AuthMiddleware authMiddleware = new AuthMiddleware(tokenService);
            NotificationService notificationService = new NotificationService();

            AuthService authService = new AuthService(userDao, tokenService);
            AdminService adminService = new AdminService(userDao, otpConfigDao);

            OtpService otpService = new OtpService(
                    userDao,
                    otpConfigDao,
                    otpCodeDao,
                    notificationService
            );

            OtpExpirationService otpExpirationService = new OtpExpirationService(
                    otpService,
                    AppConfig.getInt("OTP_EXPIRATION_CHECK_INTERVAL_SECONDS")
            );

            int port = AppConfig.getInt("APP_PORT");

            HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

            AuthHandler authHandler = new AuthHandler(authService);
            AdminHandler adminHandler = new AdminHandler(adminService, authMiddleware);
            OtpHandler otpHandler = new OtpHandler(otpService, authMiddleware);

            server.createContext("/api/auth/register", authHandler);
            server.createContext("/api/auth/login", authHandler);

            server.createContext("/api/admin/otp-config", adminHandler);
            server.createContext("/api/admin/users", adminHandler);

            server.createContext("/api/otp/generate", otpHandler);
            server.createContext("/api/otp/validate", otpHandler);

            server.setExecutor(null);
            server.start();

            otpExpirationService.start();

            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                log.info("Stopping OTP Service...");

                otpExpirationService.stop();
                server.stop(0);

                log.info("OTP Service stopped");
            }));

            log.info("OTP Service started on port {}", port);

        } catch (Exception e) {
            log.error("Application startup failed", e);
        }
    }
}