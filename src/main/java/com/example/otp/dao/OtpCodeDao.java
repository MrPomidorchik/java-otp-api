package com.example.otp.dao;

import com.example.otp.model.OtpCode;

import java.util.Optional;

public interface OtpCodeDao {

    OtpCode create(OtpCode otpCode);

    Optional<OtpCode> findActiveByUserIdAndOperationId(long userId, String operationId);

    void markUsed(long otpCodeId);

    void markExpired(long otpCodeId);

    int markExpiredCodes();
}