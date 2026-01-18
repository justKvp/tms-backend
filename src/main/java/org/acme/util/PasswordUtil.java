package org.acme.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.concurrent.ThreadLocalRandom;

public class PasswordUtil {

    private static final int SALT_LENGTH = 16;

    /** Генерация случайной соли */
    public static byte[] generateSalt() {
        byte[] salt = new byte[SALT_LENGTH];
        ThreadLocalRandom.current().nextBytes(salt);
        return salt;
    }

    /** Вычисление SHA-256 хэша от пароля и соли */
    public static byte[] hashPassword(String password, byte[] salt) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(salt);
            return digest.digest(password.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not supported", e);
        }
    }

    /** Проверка пароля */
    public static boolean verifyPassword(String password, byte[] salt, byte[] hash) {
        byte[] computed = hashPassword(password, salt);
        if (computed.length != hash.length) return false;
        for (int i = 0; i < hash.length; i++) {
            if (computed[i] != hash[i]) return false;
        }
        return true;
    }
}
