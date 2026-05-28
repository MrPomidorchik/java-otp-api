package com.example.otp.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConfig {

    private DatabaseConfig() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                AppConfig.getRequired("DB_URL"),
                AppConfig.getRequired("DB_USER"),
                AppConfig.getRequired("DB_PASSWORD")
        );
    }
}