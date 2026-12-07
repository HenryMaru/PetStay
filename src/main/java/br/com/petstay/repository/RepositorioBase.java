package br.com.petstay.repository;

import br.com.petstay.model.Identificavel;
import br.com.petstay.persistencia.JPAUtil;
import br.com.petstay.persistencia.PersistenciaException;

import java.util.List;
import java.util.Optional;

/**
 * Operações CRUD comuns a todas as entidades. Cada operação de escrita é
 * executada em sua própria transação (com rollback automático em caso de falha).
 */
public abstract class RepositorioBase<T extends Identificavel> {

    protected final Class<T> tipo;

    protected RepositorioBase(Class<T> tipo) {
        this.tipo = tipo;
    }

    public T salvar(T entidade) {
        return JPAUtil.executarEmTransacao(em -> {
            if (entidade.getId() == null) {
                em.persist(entidade);
                return entidade;
            }
            return em.merge(entidade);
        });
    }

    public void excluir(Long id) {
        JPAUtil.executarEmTransacao(em -> {
            T entidade = em.find(tipo, id);
            if (entidade == null) {
                throw new PersistenciaException("O registro não existe mais no banco de dados.", null);
            }
            em.remove(entidade);
            return null;
        });
    }

    public Optional<T> buscarPorId(Long id) {
        return JPAUtil.executarConsulta(em -> Optional.ofNullable(em.find(tipo, id)));
    }

    public List<T> listarTodos() {
        return JPAUtil.executarConsulta(em -> em.createQuery(consultaListagem(), tipo).getResultList());
    }

    public long contar() {
        return JPAUtil.executarConsulta(em -> em
                .createQuery("select count(e) from " + tipo.getSimpleName() + " e", Long.class)
                .getSingleResult());
    }

    /** JPQL usada na listagem; subclasses sobrescrevem para ordenar ou buscar relacionamentos. */
    protected String consultaListagem() {
        return "select e from " + tipo.getSimpleName() + " e order by e.id";
    }

    /** Verifica se já existe outro registro com o mesmo valor em um campo único. */
    protected boolean existeOutroComValor(String campo, Object valor, Long idIgnorado) {
        String jpql = "select count(e) from " + tipo.getSimpleName() + " e where lower(e." + campo
                + ") = lower(:valor) and e.id <> :id";
        return JPAUtil.executarConsulta(em -> em.createQuery(jpql, Long.class)
                .setParameter("valor", valor)
                .setParameter("id", idIgnorado == null ? -1L : idIgnorado)
                .getSingleResult()) > 0;
    }
}
