package br.com.petstay.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Validador fluente: acumula os erros encontrados e lança uma única
 * {@link ValidacaoException} em {@link #validar()}.
 */
public class Validador {

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private final List<String> erros = new ArrayList<>();

    public Validador obrigatorio(Object valor, String campo) {
        boolean vazio = valor == null || (valor instanceof String texto && texto.isBlank());
        return se(vazio, "O campo \"" + campo + "\" é obrigatório.");
    }

    public Validador tamanhoEntre(String valor, int minimo, int maximo, String campo) {
        if (valor == null || valor.isBlank()) {
            return this;
        }
        int tamanho = valor.trim().length();
        return se(tamanho < minimo || tamanho > maximo,
                "O campo \"" + campo + "\" deve ter entre " + minimo + " e " + maximo + " caracteres.");
    }

    public Validador cpf(String cpf) {
        if (cpf == null || cpf.isBlank()) {
            return this;
        }
        return se(!cpfValido(cpf), "O CPF informado é inválido.");
    }

    public Validador telefone(String telefone) {
        if (telefone == null || telefone.isBlank()) {
            return this;
        }
        int digitos = somenteDigitos(telefone).length();
        return se(digitos < 10 || digitos > 11, "O telefone deve ter DDD e 8 ou 9 dígitos.");
    }

    public Validador email(String email) {
        if (email == null || email.isBlank()) {
            return this;
        }
        return se(!EMAIL.matcher(email.trim()).matches(), "O e-mail informado é inválido.");
    }

    public Validador positivo(BigDecimal valor, String campo) {
        return se(valor != null && valor.signum() <= 0, "O campo \"" + campo + "\" deve ser maior que zero.");
    }

    public Validador positivo(Number valor, String campo) {
        return se(valor != null && valor.doubleValue() <= 0, "O campo \"" + campo + "\" deve ser maior que zero.");
    }

    /** Registra a mensagem caso a condição de erro seja verdadeira. */
    public Validador se(boolean condicaoDeErro, String mensagem) {
        if (condicaoDeErro) {
            erros.add(mensagem);
        }
        return this;
    }

    public boolean possuiErros() {
        return !erros.isEmpty();
    }

    public void validar() {
        if (possuiErros()) {
            throw new ValidacaoException(erros);
        }
    }

    public static String somenteDigitos(String valor) {
        return valor == null ? "" : valor.replaceAll("\\D", "");
    }

    /** Valida os dígitos verificadores do CPF. */
    public static boolean cpfValido(String cpf) {
        String digitos = somenteDigitos(cpf);
        if (digitos.length() != 11 || digitos.chars().distinct().count() == 1) {
            return false;
        }
        return digitoVerificador(digitos, 9) == digitos.charAt(9) - '0'
                && digitoVerificador(digitos, 10) == digitos.charAt(10) - '0';
    }

    private static int digitoVerificador(String digitos, int quantidade) {
        int soma = 0;
        for (int i = 0; i < quantidade; i++) {
            soma += (digitos.charAt(i) - '0') * (quantidade + 1 - i);
        }
        int resto = (soma * 10) % 11;
        return resto == 10 ? 0 : resto;
    }
}
