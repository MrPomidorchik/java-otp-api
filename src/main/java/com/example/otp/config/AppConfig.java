package com.example.otp.config;

import io.github.cdimascio.dotenv.Dotenv;

public class AppConfig {

    private static final Dotenv dotenv = Dotenv.configure()
            .ignoreIfMissing()
            .load();

    private AppConfig() {
    }

    public static String get(String key) {
        String value = System.getenv(key);

        if (value != null && !value.isBlank()) {
            return value;
        }

        return dotenv.get(key);
    }

    public static String getRequired(String key) {
        String value = get(key);

        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing required environment variable: " + key);
        }

        return value;
    }

    public static int getInt(String key) {
        return Integer.parseInt(getRequired(key));
    }
}
