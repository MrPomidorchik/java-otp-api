package com.example.otp.dao;

import com.example.otp.config.DatabaseConfig;
import com.example.otp.model.Role;
import com.example.otp.model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcUserDao implements UserDao {

    @Override
    public User create(User user) {
        String sql = """
                INSERT INTO users (
                    login,
                    password_hash,
                    role,
                    email,
                    phone,
                    telegram_chat_id
                )
                VALUES (?, ?, ?, ?, ?, ?)
                RETURNING id, created_at
                """;

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, user.getLogin());
            statement.setString(2, user.getPasswordHash());
            statement.setString(3, user.getRole().name());
            statement.setString(4, user.getEmail());
            statement.setString(5, user.getPhone());
            statement.setString(6, user.getTelegramChatId());

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    user.setId(resultSet.getLong("id"));
                    user.setCreatedAt(resultSet.getTimestamp("created_at").toLocalDateTime());
                    return user;
                }
            }

            throw new SQLException("User was not created");

        } catch (SQLException e) {
            throw new RuntimeException("Failed to create user", e);
        }
    }

    @Override
    public Optional<User> findById(long id) {
        String sql = """
                SELECT id, login, password_hash, role, email, phone, telegram_chat_id, created_at
                FROM users
                WHERE id = ?
                """;

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapUser(resultSet));
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find user by id", e);
        }
    }

    @Override
    public Optional<User> findByLogin(String login) {
        String sql = """
                SELECT id, login, password_hash, role, email, phone, telegram_chat_id, created_at
                FROM users
                WHERE login = ?
                """;

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, login);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapUser(resultSet));
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find user by login", e);
        }
    }

    @Override
    public boolean existsAdmin() {
        String sql = """
                SELECT EXISTS (
                    SELECT 1
                    FROM users
                    WHERE role = 'ADMIN'
                )
                """;

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            resultSet.next();
            return resultSet.getBoolean(1);

        } catch (SQLException e) {
            throw new RuntimeException("Failed to check admin existence", e);
        }
    }

    @Override
    public List<User> findAllNonAdmins() {
        String sql = """
                SELECT id, login, password_hash, role, email, phone, telegram_chat_id, created_at
                FROM users
                WHERE role <> 'ADMIN'
                ORDER BY id
                """;

        List<User> users = new ArrayList<>();

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                users.add(mapUser(resultSet));
            }

            return users;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find non-admin users", e);
        }
    }

    @Override
    public void deleteById(long id) {
        String sql = """
                DELETE FROM users
                WHERE id = ?
                """;

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);
            statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete user by id", e);
        }
    }

    private User mapUser(ResultSet resultSet) throws SQLException {
        Timestamp createdAt = resultSet.getTimestamp("created_at");

        return new User(
                resultSet.getLong("id"),
                resultSet.getString("login"),
                resultSet.getString("password_hash"),
                Role.valueOf(resultSet.getString("role")),
                resultSet.getString("email"),
                resultSet.getString("phone"),
                resultSet.getString("telegram_chat_id"),
                createdAt == null ? null : createdAt.toLocalDateTime()
        );
    }
}