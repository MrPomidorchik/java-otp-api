package com.example.otp.dao;

import com.example.otp.model.OtpConfig;

public interface OtpConfigDao {

    OtpConfig getConfig();

    OtpConfig updateConfig(int codeLength, int lifetimeSeconds);
}