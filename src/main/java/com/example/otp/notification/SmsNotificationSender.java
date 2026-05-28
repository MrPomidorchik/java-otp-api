package com.example.otp.notification;

import com.example.otp.config.AppConfig;
import com.example.otp.model.User;
import org.jsmpp.bean.Alphabet;
import org.jsmpp.bean.BindType;
import org.jsmpp.bean.ESMClass;
import org.jsmpp.bean.GeneralDataCoding;
import org.jsmpp.bean.NumberingPlanIndicator;
import org.jsmpp.bean.RegisteredDelivery;
import org.jsmpp.bean.SMSCDeliveryReceipt;
import org.jsmpp.bean.TypeOfNumber;
import org.jsmpp.session.BindParameter;
import org.jsmpp.session.SMPPSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;

public class SmsNotificationSender implements NotificationSender {

    private static final Logger log = LoggerFactory.getLogger(SmsNotificationSender.class);

    private final String host;
    private final int port;
    private final String systemId;
    private final String password;
    private final String systemType;
    private final String sourceAddress;

    public SmsNotificationSender() {
        this.host = AppConfig.getRequired("SMPP_HOST");
        this.port = AppConfig.getInt("SMPP_PORT");
        this.systemId = AppConfig.getRequired("SMPP_SYSTEM_ID");
        this.password = AppConfig.getRequired("SMPP_PASSWORD");
        this.systemType = AppConfig.getRequired("SMPP_SYSTEM_TYPE");
        this.sourceAddress = AppConfig.getRequired("SMPP_SOURCE_ADDR");
    }

    @Override
    public void send(User user, String code, String operationId) {
        if (isBlank(user.getPhone())) {
            throw new IllegalArgumentException("User phone is required for SMS delivery");
        }

        SMPPSession session = new SMPPSession();

        try {
            BindParameter bindParameter = new BindParameter(
                    BindType.BIND_TX,
                    systemId,
                    password,
                    systemType,
                    TypeOfNumber.UNKNOWN,
                    NumberingPlanIndicator.UNKNOWN,
                    sourceAddress
            );

            session.connectAndBind(host, port, bindParameter);

            String message = "Your OTP code for operation "
                    + operationId
                    + " is: "
                    + code;

            session.submitShortMessage(
                    systemType,
                    TypeOfNumber.UNKNOWN,
                    NumberingPlanIndicator.UNKNOWN,
                    sourceAddress,
                    TypeOfNumber.UNKNOWN,
                    NumberingPlanIndicator.UNKNOWN,
                    user.getPhone(),
                    new ESMClass(),
                    (byte) 0,
                    (byte) 1,
                    null,
                    null,
                    new RegisteredDelivery(SMSCDeliveryReceipt.DEFAULT),
                    (byte) 0,
                    new GeneralDataCoding(Alphabet.ALPHA_DEFAULT),
                    (byte) 0,
                    message.getBytes(StandardCharsets.UTF_8)
            );

            log.info(
                    "OTP sent by SMPP emulator to user={}, phone={}",
                    user.getLogin(),
                    user.getPhone()
            );

        } catch (Exception e) {
            throw new RuntimeException("Failed to send OTP by SMPP SMS emulator", e);

        } finally {
            try {
                session.unbindAndClose();
            } catch (Exception e) {
                log.warn("Failed to close SMPP session", e);
            }
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}