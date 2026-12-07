package br.com.petstay.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HexFormat;

/**
 * Geração e conferência de hashes de senha (SHA-256 com salt aleatório).
 */
public final class SenhaUtil {

    private static final SecureRandom ALEATORIO = new SecureRandom();

    private SenhaUtil() {
    }

    public static String gerarSalt() {
        byte[] salt = new byte[16];
        ALEATORIO.nextBytes(salt);
        return HexFormat.of().formatHex(salt);
    }

    public static String gerarHash(String senha, String salt) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest((salt + senha).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritmo SHA-256 indisponível", e);
        }
    }

    public static boolean confere(String senha, String salt, String hashEsperado) {
        byte[] calculado = gerarHash(senha, salt).getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(calculado, hashEsperado.getBytes(StandardCharsets.UTF_8));
    }
}
