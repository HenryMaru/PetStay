package br.com.petstay.service;

import br.com.petstay.model.Usuario;
import br.com.petstay.repository.UsuarioRepository;

public class AutenticacaoService {

    private final UsuarioRepository usuarioRepository = new UsuarioRepository();

    public Usuario autenticar(String login, String senha) {
        new Validador()
                .obrigatorio(login, "Usuário")
                .obrigatorio(senha, "Senha")
                .validar();

        return usuarioRepository.buscarPorLogin(login.trim())
                .filter(usuario -> SenhaUtil.confere(senha, usuario.getSalt(), usuario.getSenhaHash()))
                .orElseThrow(() -> new NegocioException("Usuário ou senha inválidos."));
    }
}
