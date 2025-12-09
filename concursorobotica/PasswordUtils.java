package com.example.concursorobotica;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtils {

    // Encriptar contraseña con BCrypt
    public static String hashPassword(String password) {
        try {
            return BCrypt.hashpw(password, BCrypt.gensalt(12));
        } catch (Exception e) {
            return BCrypt.hashpw(password, BCrypt.gensalt());
        }
    }

    // Verificar contraseña con soporte para: BCrypt, hash numérico y texto plano
    public static boolean verifyPassword(String password, String storedHash) {
        if (password == null || storedHash == null) {
            return false;
        }

        storedHash = storedHash.trim();
        password = password.trim();

        try {
            // 1. Verificar si es hash BCrypt
            if (isBCryptHash(storedHash)) {
                return BCrypt.checkpw(password, storedHash);
            }

            // 2. Verificar si es hash numérico (hashCode antiguo)
            if (esNumeroValido(storedHash)) {
                try {
                    long numericHash = Long.parseLong(storedHash);
                    long passwordHash = (long) password.hashCode();
                    return numericHash == passwordHash;
                } catch (NumberFormatException ignored) {
                }
            }

            // 3. Comparación directa de texto
            return password.equals(storedHash);

        } catch (Exception e) {
            return false;
        }
    }

    // Verificar si es número válido
    private static boolean esNumeroValido(String str) {
        if (str == null || str.isEmpty()) {
            return false;
        }
        int start = (str.charAt(0) == '-') ? 1 : 0;

        if (start == 1 && str.length() == 1) {
            return false;
        }

        for (int i = start; i < str.length(); i++) {
            char c = str.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return true;
    }

    // Verificar si es hash BCrypt válido
    public static boolean isBCryptHash(String hash) {
        if (hash == null || hash.length() < 10) {
            return false;
        }
        return hash.startsWith("$2a$") ||
                hash.startsWith("$2b$") ||
                hash.startsWith("$2y$") ||
                hash.startsWith("$2x$");
    }

    // Generar BCrypt desde cualquier tipo de contraseña antigua
    public static String migrateToBCrypt(String password) {
        return hashPassword(password);
    }
}
