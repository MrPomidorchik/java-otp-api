package com.example.otp.service;

import com.example.otp.dao.OtpConfigDao;
import com.example.otp.dao.UserDao;
import com.example.otp.dto.OtpConfigRequest;
import com.example.otp.dto.OtpConfigResponse;
import com.example.otp.dto.UserResponse;
import com.example.otp.model.Role;
import com.example.otp.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class AdminService {

    private static final Logger log = LoggerFactory.getLogger(AdminService.class);

    private final UserDao userDao;
    private final OtpConfigDao otpConfigDao;

    public AdminService(UserDao userDao, OtpConfigDao otpConfigDao) {
        this.userDao = userDao;
        this.otpConfigDao = otpConfigDao;
    }

    public OtpConfigResponse getOtpConfig() {
        return OtpConfigResponse.fromConfig(otpConfigDao.getConfig());
    }

    public OtpConfigResponse updateOtpConfig(OtpConfigRequest request) {
        validateOtpConfigRequest(request);

        var updatedConfig = otpConfigDao.updateConfig(
                request.getCodeLength(),
                request.getLifetimeSeconds()
        );

        log.info(
                "OTP config updated: codeLength={}, lifetimeSeconds={}",
                updatedConfig.getCodeLength(),
                updatedConfig.getLifetimeSeconds()
        );

        return OtpConfigResponse.fromConfig(updatedConfig);
    }

    public List<UserResponse> getAllUsers() {
        return userDao.findAllNonAdmins()
                .stream()
                .map(UserResponse::fromUser)
                .toList();
    }

    public void deleteUser(long userId) {
        User user = userDao.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (user.getRole() == Role.ADMIN) {
            throw new IllegalArgumentException("Admin cannot be deleted through this endpoint");
        }

        userDao.deleteById(userId);

        log.info("User deleted: id={}, login={}", user.getId(), user.getLogin());
    }

    private void validateOtpConfigRequest(OtpConfigRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request body is required");
        }

        if (request.getCodeLength() < 4 || request.getCodeLength() > 10) {
            throw new IllegalArgumentException("Code length must be between 4 and 10");
        }

        if (request.getLifetimeSeconds() <= 0) {
            throw new IllegalArgumentException("Lifetime seconds must be greater than 0");
        }
    }
}