package br.com.petstay.service;

import java.util.List;

/**
 * Dados informados inválidos. Reúne todos os problemas encontrados para que o
 * usuário possa corrigi-los de uma só vez.
 */
public class ValidacaoException extends NegocioException {

    private final List<String> erros;

    public ValidacaoException(List<String> erros) {
        super("• " + String.join("\n• ", erros));
        this.erros = List.copyOf(erros);
    }

    public ValidacaoException(String erro) {
        this(List.of(erro));
    }

    public List<String> getErros() {
        return erros;
    }
}
