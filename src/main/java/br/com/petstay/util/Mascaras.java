package br.com.petstay.util;

import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;

import java.util.function.UnaryOperator;
import java.util.regex.Pattern;

/**
 * Máscaras de entrada aplicadas com {@link TextFormatter}.
 */
public final class Mascaras {

    private static final Pattern DECIMAL = Pattern.compile("\\d{0,7}([,]\\d{0,2})?");
    private static final Pattern INTEIRO = Pattern.compile("\\d{0,4}");

    private Mascaras() {
    }

    public static void cpf(TextField campo) {
        aplicarPadrao(campo, 11, digitos -> formatar(digitos, "###.###.###-##"));
    }

    public static void telefone(TextField campo) {
        aplicarPadrao(campo, 11, digitos -> formatar(digitos,
                digitos.length() > 10 ? "(##) #####-####" : "(##) ####-####"));
    }

    /** Valores monetários/decimais com vírgula e até duas casas. */
    public static void decimal(TextField campo) {
        campo.setTextFormatter(new TextFormatter<>(change -> {
            String novo = change.getControlNewText().replace('.', ',');
            if (!DECIMAL.matcher(novo).matches()) {
                return null;
            }
            change.setText(change.getText().replace('.', ','));
            return change;
        }));
    }

    public static void inteiro(TextField campo) {
        campo.setTextFormatter(new TextFormatter<>(change ->
                INTEIRO.matcher(change.getControlNewText()).matches() ? change : null));
    }

    private static void aplicarPadrao(TextField campo, int maximoDigitos, UnaryOperator<String> formatador) {
        campo.setTextFormatter(new TextFormatter<>(change -> {
            if (!change.isContentChange()) {
                return change;
            }
            String digitosAntes = somenteDigitos(change.getControlText());
            String digitos = somenteDigitos(change.getControlNewText());
            // Ao apagar um caractere da máscara (ponto, traço...), apaga também o dígito anterior
            if (change.isDeleted() && digitos.equals(digitosAntes) && !digitos.isEmpty()) {
                digitos = digitos.substring(0, digitos.length() - 1);
            }
            if (digitos.length() > maximoDigitos) {
                digitos = digitos.substring(0, maximoDigitos);
            }
            String formatado = formatador.apply(digitos);
            change.setRange(0, change.getControlText().length());
            change.setText(formatado);
            change.setCaretPosition(formatado.length());
            change.setAnchor(formatado.length());
            return change;
        }));
    }

    private static String formatar(String digitos, String padrao) {
        StringBuilder resultado = new StringBuilder();
        int indice = 0;
        for (char simbolo : padrao.toCharArray()) {
            if (indice >= digitos.length()) {
                break;
            }
            resultado.append(simbolo == '#' ? digitos.charAt(indice++) : simbolo);
        }
        return resultado.toString();
    }

    private static String somenteDigitos(String texto) {
        return texto == null ? "" : texto.replaceAll("\\D", "");
    }
}
