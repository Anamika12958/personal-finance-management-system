package com.myfinance.service;

import org.mindrot.jbcrypt.BCrypt;

/**
 * BCrypt password hashing and verification service.
 */
public class PasswordService {

    public static String hashPassword(String plainText) {
        if (plainText == null || plainText.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty");
        }
        return BCrypt.hashpw(plainText, BCrypt.gensalt());
    }

    public static boolean checkPassword(String plainText, String hashed) {
        if (plainText == null || hashed == null || !hashed.startsWith("$2")) {
            return false;
        }
        return BCrypt.checkpw(plainText, hashed);
    }
}
