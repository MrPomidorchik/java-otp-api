package com.example.otp.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class OtpExpirationService {

    private static final Logger log = LoggerFactory.getLogger(OtpExpirationService.class);

    private final OtpService otpService;
    private final long intervalSeconds;
    private final ScheduledExecutorService scheduler;

    public OtpExpirationService(OtpService otpService, long intervalSeconds) {
        this.otpService = otpService;
        this.intervalSeconds = intervalSeconds;
        this.scheduler = Executors.newSingleThreadScheduledExecutor(runnable -> {
            Thread thread = new Thread(runnable);
            thread.setName("otp-expiration-worker");
            thread.setDaemon(true);
            return thread;
        });
    }

    public void start() {
        if (intervalSeconds <= 0) {
            throw new IllegalArgumentException("OTP expiration interval must be greater than 0");
        }

        scheduler.scheduleAtFixedRate(
                this::expireCodesSafely,
                intervalSeconds,
                intervalSeconds,
                TimeUnit.SECONDS
        );

        log.info("OTP expiration service started with interval {} seconds", intervalSeconds);
    }

    public void stop() {
        scheduler.shutdown();

        try {
            if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }

            log.info("OTP expiration service stopped");

        } catch (InterruptedException e) {
            scheduler.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    private void expireCodesSafely() {
        try {
            int expiredCount = otpService.markExpiredCodes();

            if (expiredCount > 0) {
                log.info("OTP expiration check completed. Expired codes: {}", expiredCount);
            }

        } catch (Exception e) {
            log.error("OTP expiration check failed", e);
        }
    }
}