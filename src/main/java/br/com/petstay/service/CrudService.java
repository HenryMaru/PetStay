package br.com.petstay.service;

import br.com.petstay.model.Identificavel;
import br.com.petstay.repository.RepositorioBase;

import java.util.List;

/**
 * Fluxo padrão de cadastro: valida os dados e as regras de negócio antes de
 * delegar a gravação ou exclusão ao repositório.
 */
public abstract class CrudService<T extends Identificavel> {

    protected final RepositorioBase<T> repositorio;

    protected CrudService(RepositorioBase<T> repositorio) {
        this.repositorio = repositorio;
    }

    public List<T> listarTodos() {
        return repositorio.listarTodos();
    }

    public T salvar(T entidade) {
        validar(entidade);
        return repositorio.salvar(entidade);
    }

    public void excluir(T entidade) {
        validarExclusao(entidade);
        repositorio.excluir(entidade.getId());
    }

    public long contar() {
        return repositorio.contar();
    }

    protected abstract void validar(T entidade);

    /** Regras que impedem a exclusão; por padrão, qualquer registro pode ser excluído. */
    protected void validarExclusao(T entidade) {
    }

    protected static String aparar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
