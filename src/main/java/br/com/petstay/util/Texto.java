package br.com.petstay.util;

import java.text.Normalizer;
import java.util.Locale;

public final class Texto {

    private Texto() {
    }

    /** Remove acentos e converte para minúsculas, permitindo pesquisas tolerantes. */
    public static String normalizar(String valor) {
        if (valor == null) {
            return "";
        }
        String semAcento = Normalizer.normalize(valor, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return semAcento.toLowerCase(Locale.ROOT).trim();
    }

    public static boolean contem(String valor, String termoNormalizado) {
        return normalizar(valor).contains(termoNormalizado);
    }
}
