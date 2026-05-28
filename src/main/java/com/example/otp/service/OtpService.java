package com.example.otp.service;

import com.example.otp.dao.OtpCodeDao;
import com.example.otp.dao.OtpConfigDao;
import com.example.otp.dao.UserDao;
import com.example.otp.dto.GenerateOtpRequest;
import com.example.otp.dto.GenerateOtpResponse;
import com.example.otp.dto.ValidateOtpRequest;
import com.example.otp.dto.ValidateOtpResponse;
import com.example.otp.model.DeliveryChannel;
import com.example.otp.model.OtpCode;
import com.example.otp.model.OtpConfig;
import com.example.otp.model.OtpStatus;
import com.example.otp.model.User;
import com.example.otp.notification.NotificationService;
import com.example.otp.security.PasswordHasher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.security.SecureRandom;
import java.time.LocalDateTime;

public class OtpService {

    private static final Logger log = LoggerFactory.getLogger(OtpService.class);

    private final UserDao userDao;
    private final OtpConfigDao otpConfigDao;
    private final OtpCodeDao otpCodeDao;
    private final NotificationService notificationService;
    private final SecureRandom secureRandom = new SecureRandom();

    public OtpService(UserDao userDao,
                      OtpConfigDao otpConfigDao,
                      OtpCodeDao otpCodeDao,
                      NotificationService notificationService) {
        this.userDao = userDao;
        this.otpConfigDao = otpConfigDao;
        this.otpCodeDao = otpCodeDao;
        this.notificationService = notificationService;
    }

    public GenerateOtpResponse generateOtp(long userId, GenerateOtpRequest request) {
        validateGenerateRequest(request);

        User user = userDao.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        OtpConfig config = otpConfigDao.getConfig();
        DeliveryChannel channel = parseDeliveryChannel(request.getChannel());

        String plainCode = generateNumericCode(config.getCodeLength());
        String codeHash = PasswordHasher.hash(plainCode);

        LocalDateTime expiresAt = LocalDateTime.now().plusSeconds(config.getLifetimeSeconds());

        OtpCode otpCode = new OtpCode(
                user.getId(),
                request.getOperationId(),
                codeHash,
                OtpStatus.ACTIVE,
                channel,
                expiresAt
        );

        OtpCode createdOtpCode = otpCodeDao.create(otpCode);

        notificationService.send(
                channel,
                user,
                plainCode,
                request.getOperationId()
        );

        log.info(
                "OTP generated and delivered: id={}, userId={}, operationId={}, channel={}, expiresAt={}",
                createdOtpCode.getId(),
                user.getId(),
                createdOtpCode.getOperationId(),
                createdOtpCode.getDeliveryChannel(),
                createdOtpCode.getExpiresAt()
        );

        return new GenerateOtpResponse(
                createdOtpCode.getOperationId(),
                createdOtpCode.getDeliveryChannel().name(),
                createdOtpCode.getStatus().name(),
                createdOtpCode.getExpiresAt()
        );
    }

    public ValidateOtpResponse validateOtp(long userId, ValidateOtpRequest request) {
        validateValidateRequest(request);

        OtpCode otpCode = otpCodeDao.findActiveByUserIdAndOperationId(
                userId,
                request.getOperationId()
        ).orElse(null);

        if (otpCode == null) {
            return new ValidateOtpResponse(false, "Active OTP code not found");
        }

        if (otpCode.getExpiresAt().isBefore(LocalDateTime.now())) {
            otpCodeDao.markExpired(otpCode.getId());
            return new ValidateOtpResponse(false, "OTP code expired");
        }

        boolean codeValid = PasswordHasher.verify(
                request.getCode(),
                otpCode.getCodeHash()
        );

        if (!codeValid) {
            return new ValidateOtpResponse(false, "Invalid OTP code");
        }

        otpCodeDao.markUsed(otpCode.getId());

        log.info(
                "OTP validated successfully: id={}, userId={}, operationId={}",
                otpCode.getId(),
                userId,
                otpCode.getOperationId()
        );

        return new ValidateOtpResponse(true, "OTP code successfully validated");
    }

    public int markExpiredCodes() {
        int count = otpCodeDao.markExpiredCodes();

        if (count > 0) {
            log.info("Expired OTP codes marked: {}", count);
        }

        return count;
    }

    private String generateNumericCode(int length) {
        StringBuilder code = new StringBuilder();

        for (int i = 0; i < length; i++) {
            code.append(secureRandom.nextInt(10));
        }

        return code.toString();
    }

    private DeliveryChannel parseDeliveryChannel(String rawChannel) {
        try {
            return DeliveryChannel.valueOf(rawChannel.trim().toUpperCase());
        } catch (Exception e) {
            throw new IllegalArgumentException("Channel must be SMS, EMAIL, TELEGRAM or FILE");
        }
    }

    private void validateGenerateRequest(GenerateOtpRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request body is required");
        }

        if (isBlank(request.getOperationId())) {
            throw new IllegalArgumentException("Operation id is required");
        }

        if (isBlank(request.getChannel())) {
            throw new IllegalArgumentException("Channel is required");
        }
    }

    private void validateValidateRequest(ValidateOtpRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request body is required");
        }

        if (isBlank(request.getOperationId())) {
            throw new IllegalArgumentException("Operation id is required");
        }

        if (isBlank(request.getCode())) {
            throw new IllegalArgumentException("OTP code is required");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}