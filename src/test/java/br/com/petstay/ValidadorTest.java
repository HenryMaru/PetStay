package br.com.petstay;

import br.com.petstay.service.ValidacaoException;
import br.com.petstay.service.Validador;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ValidadorTest {

    @Test
    void reconheceCpfsValidosEInvalidos() {
        assertTrue(Validador.cpfValido("526.018.159-06"));
        assertTrue(Validador.cpfValido("08301661305"));
        assertFalse(Validador.cpfValido("111.111.111-11"));
        assertFalse(Validador.cpfValido("526.018.159-07"));
        assertFalse(Validador.cpfValido("123"));
    }

    @Test
    void acumulaTodosOsErros() {
        ValidacaoException erro = assertThrows(ValidacaoException.class, () -> new Validador()
                .obrigatorio("", "Nome")
                .email("email-invalido")
                .telefone("123")
                .validar());
        assertEquals(3, erro.getErros().size());
    }
}
