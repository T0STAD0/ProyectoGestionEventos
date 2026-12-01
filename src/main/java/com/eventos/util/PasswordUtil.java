package com.eventos.util;

import org.mindrot.jbcrypt.BCrypt;

/** Hash y verificación de contraseñas con BCrypt. */
public final class PasswordUtil {

    private static final int COSTO = 12;

    private PasswordUtil() {
    }

    public static String hash(String textoPlano) {
        return BCrypt.hashpw(textoPlano, BCrypt.gensalt(COSTO));
    }

    public static boolean verificar(String textoPlano, String hash) {
        if (textoPlano == null || hash == null) {
            return false;
        }
        try {
            return BCrypt.checkpw(textoPlano, hash);
        } catch (IllegalArgumentException e) { // hash con formato inválido
            return false;
        }
    }
}
