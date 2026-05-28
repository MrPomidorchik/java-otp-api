package com.example.otp.security;

import at.favre.lib.crypto.bcrypt.BCrypt;

public class PasswordHasher {

    private static final int COST = 12;

    private PasswordHasher() {
    }

    public static String hash(String password) {
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Password cannot be empty");
        }

        return BCrypt.withDefaults()
                .hashToString(COST, password.toCharArray());
    }

    public static boolean verify(String password, String passwordHash) {
        if (password == null || passwordHash == null) {
            return false;
        }

        return BCrypt.verifyer()
                .verify(password.toCharArray(), passwordHash)
                .verified;
    }
}