package com.example.otp.dao;

import com.example.otp.config.DatabaseConfig;
import com.example.otp.model.DeliveryChannel;
import com.example.otp.model.OtpCode;
import com.example.otp.model.OtpStatus;

import java.sql.*;
import java.util.Optional;

public class JdbcOtpCodeDao implements OtpCodeDao {

    @Override
    public OtpCode create(OtpCode otpCode) {
        String sql = """
                INSERT INTO otp_codes (
                    user_id,
                    operation_id,
                    code_hash,
                    status,
                    delivery_channel,
                    expires_at
                )
                VALUES (?, ?, ?, ?, ?, ?)
                RETURNING id, created_at
                """;

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, otpCode.getUserId());
            statement.setString(2, otpCode.getOperationId());
            statement.setString(3, otpCode.getCodeHash());
            statement.setString(4, otpCode.getStatus().name());
            statement.setString(5, otpCode.getDeliveryChannel().name());
            statement.setTimestamp(6, Timestamp.valueOf(otpCode.getExpiresAt()));

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    otpCode.setId(resultSet.getLong("id"));
                    otpCode.setCreatedAt(resultSet.getTimestamp("created_at").toLocalDateTime());
                    return otpCode;
                }
            }

            throw new SQLException("OTP code was not created");

        } catch (SQLException e) {
            throw new RuntimeException("Failed to create OTP code", e);
        }
    }

    @Override
    public Optional<OtpCode> findActiveByUserIdAndOperationId(long userId, String operationId) {
        String sql = """
                SELECT id,
                       user_id,
                       operation_id,
                       code_hash,
                       status,
                       delivery_channel,
                       created_at,
                       expires_at,
                       used_at
                FROM otp_codes
                WHERE user_id = ?
                  AND operation_id = ?
                  AND status = 'ACTIVE'
                ORDER BY created_at DESC
                LIMIT 1
                """;

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, userId);
            statement.setString(2, operationId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapOtpCode(resultSet));
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find active OTP code", e);
        }
    }

    @Override
    public void markUsed(long otpCodeId) {
        String sql = """
                UPDATE otp_codes
                SET status = 'USED',
                    used_at = CURRENT_TIMESTAMP
                WHERE id = ?
                """;

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, otpCodeId);
            statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to mark OTP code as used", e);
        }
    }

    @Override
    public void markExpired(long otpCodeId) {
        String sql = """
                UPDATE otp_codes
                SET status = 'EXPIRED'
                WHERE id = ?
                  AND status = 'ACTIVE'
                """;

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, otpCodeId);
            statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to mark OTP code as expired", e);
        }
    }

    @Override
    public int markExpiredCodes() {
        String sql = """
                UPDATE otp_codes
                SET status = 'EXPIRED'
                WHERE status = 'ACTIVE'
                  AND expires_at < CURRENT_TIMESTAMP
                """;

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            return statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to mark expired OTP codes", e);
        }
    }

    private OtpCode mapOtpCode(ResultSet resultSet) throws SQLException {
        Timestamp usedAt = resultSet.getTimestamp("used_at");

        return new OtpCode(
                resultSet.getLong("id"),
                resultSet.getLong("user_id"),
                resultSet.getString("operation_id"),
                resultSet.getString("code_hash"),
                OtpStatus.valueOf(resultSet.getString("status")),
                DeliveryChannel.valueOf(resultSet.getString("delivery_channel")),
                resultSet.getTimestamp("created_at").toLocalDateTime(),
                resultSet.getTimestamp("expires_at").toLocalDateTime(),
                usedAt == null ? null : usedAt.toLocalDateTime()
        );
    }
}