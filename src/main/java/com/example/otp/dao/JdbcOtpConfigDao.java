package com.example.otp.dao;

import com.example.otp.config.DatabaseConfig;
import com.example.otp.model.OtpConfig;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class JdbcOtpConfigDao implements OtpConfigDao {

    @Override
    public OtpConfig getConfig() {
        String sql = """
                SELECT id, code_length, lifetime_seconds, updated_at
                FROM otp_config
                WHERE id = 1
                """;

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            if (resultSet.next()) {
                return mapConfig(resultSet);
            }

            throw new IllegalStateException("OTP config not found");

        } catch (SQLException e) {
            throw new RuntimeException("Failed to get OTP config", e);
        }
    }

    @Override
    public OtpConfig updateConfig(int codeLength, int lifetimeSeconds) {
        String sql = """
                UPDATE otp_config
                SET code_length = ?,
                    lifetime_seconds = ?,
                    updated_at = CURRENT_TIMESTAMP
                WHERE id = 1
                RETURNING id, code_length, lifetime_seconds, updated_at
                """;

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, codeLength);
            statement.setInt(2, lifetimeSeconds);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapConfig(resultSet);
                }
            }

            throw new IllegalStateException("OTP config was not updated");

        } catch (SQLException e) {
            throw new RuntimeException("Failed to update OTP config", e);
        }
    }

    private OtpConfig mapConfig(ResultSet resultSet) throws SQLException {
        return new OtpConfig(
                resultSet.getShort("id"),
                resultSet.getInt("code_length"),
                resultSet.getInt("lifetime_seconds"),
                resultSet.getTimestamp("updated_at").toLocalDateTime()
        );
    }
}