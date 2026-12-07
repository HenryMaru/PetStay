package br.com.petstay.repository;

import br.com.petstay.model.Usuario;
import br.com.petstay.persistencia.JPAUtil;

import java.util.Optional;

public class UsuarioRepository extends RepositorioBase<Usuario> {

    public UsuarioRepository() {
        super(Usuario.class);
    }

    public Optional<Usuario> buscarPorLogin(String login) {
        return JPAUtil.executarConsulta(em -> em
                .createQuery("select u from Usuario u where lower(u.login) = lower(:login)", Usuario.class)
                .setParameter("login", login)
                .getResultStream()
                .findFirst());
    }
}
