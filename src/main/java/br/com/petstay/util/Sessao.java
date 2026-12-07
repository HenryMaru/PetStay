package br.com.petstay.util;

import br.com.petstay.model.Usuario;

/**
 * Mantém o usuário autenticado durante a execução da aplicação.
 */
public final class Sessao {

    private static Usuario usuario;

    private Sessao() {
    }

    public static void iniciar(Usuario usuarioAutenticado) {
        usuario = usuarioAutenticado;
    }

    public static void encerrar() {
        usuario = null;
    }

    public static Usuario getUsuario() {
        return usuario;
    }

    public static boolean isAdministrador() {
        return usuario != null && usuario.isAdministrador();
    }
}
