package br.com.petstay.util;

import br.com.petstay.service.ValidacaoException;

import java.math.BigDecimal;

/**
 * Converte o texto digitado nos campos para os tipos do modelo, gerando
 * mensagens de validação quando o valor não pode ser interpretado.
 */
public final class Conversor {

    private Conversor() {
    }

    public static BigDecimal decimal(String texto, String campo) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        try {
            return new BigDecimal(texto.trim().replace(".", "").replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new ValidacaoException("O valor informado em \"" + campo + "\" não é um número válido.");
        }
    }

    public static Double decimalComoDouble(String texto, String campo) {
        BigDecimal valor = decimal(texto, campo);
        return valor == null ? null : valor.doubleValue();
    }

    public static Integer inteiro(String texto, String campo) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        try {
            return Integer.valueOf(texto.trim());
        } catch (NumberFormatException e) {
            throw new ValidacaoException("O valor informado em \"" + campo + "\" não é um número inteiro válido.");
        }
    }

    public static String texto(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
