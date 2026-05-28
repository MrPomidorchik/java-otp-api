package com.example.otp.notification;

import com.example.otp.config.AppConfig;
import com.example.otp.model.User;
import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Properties;

public class EmailNotificationSender implements NotificationSender {

    private static final Logger log = LoggerFactory.getLogger(EmailNotificationSender.class);

    private final String username;
    private final String password;
    private final String fromEmail;
    private final Session session;

    public EmailNotificationSender() {
        this.username = AppConfig.getRequired("EMAIL_USERNAME");
        this.password = AppConfig.getRequired("EMAIL_PASSWORD");
        this.fromEmail = AppConfig.getRequired("EMAIL_FROM");
        this.session = createSession();
    }

    @Override
    public void send(User user, String code, String operationId) {
        if (isBlank(user.getEmail())) {
            throw new IllegalArgumentException("User email is required for EMAIL delivery");
        }

        try {
            Message message = new MimeMessage(session);

            message.setFrom(new InternetAddress(fromEmail));
            message.setRecipient(
                    Message.RecipientType.TO,
                    new InternetAddress(user.getEmail())
            );

            message.setSubject("Your OTP Code");

            message.setText(
                    "Your verification code for operation "
                            + operationId
                            + " is: "
                            + code
            );

            Transport.send(message);

            log.info(
                    "OTP sent by SMTP email to user={}, email={}",
                    user.getLogin(),
                    user.getEmail()
            );

        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send OTP by email", e);
        }
    }

    private Session createSession() {
        Properties props = new Properties();

        props.put("mail.smtp.host", AppConfig.getRequired("EMAIL_SMTP_HOST"));
        props.put("mail.smtp.port", AppConfig.getRequired("EMAIL_SMTP_PORT"));
        props.put("mail.smtp.auth", AppConfig.getRequired("EMAIL_SMTP_AUTH"));
        props.put("mail.smtp.starttls.enable", AppConfig.getRequired("EMAIL_SMTP_STARTTLS_ENABLE"));

        return Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        });
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}