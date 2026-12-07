package br.com.petstay.persistencia;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;
import jakarta.persistence.PersistenceException;

import java.util.Map;
import java.util.function.Function;

/**
 * Ponto central de acesso ao JPA: cria o EntityManagerFactory e executa
 * operações dentro de transações, garantindo commit, rollback e fechamento
 * do EntityManager.
 */
public final class JPAUtil {

    private static final String UNIDADE_PERSISTENCIA = "petstayPU";
    private static final String PROPRIEDADE_BANCO = "petstay.db";

    private static EntityManagerFactory fabrica;

    static {
        // Direciona os logs do Hibernate para o SLF4J (nível configurado em simplelogger.properties)
        System.setProperty("org.jboss.logging.provider", "slf4j");
    }

    private JPAUtil() {
    }

    public static synchronized void inicializar() {
        if (fabrica == null) {
            try {
                String url = "jdbc:sqlite:" + caminhoBanco() + "?foreign_keys=on";
                fabrica = Persistence.createEntityManagerFactory(UNIDADE_PERSISTENCIA,
                        Map.of("jakarta.persistence.jdbc.url", url));
            } catch (RuntimeException e) {
                throw new PersistenciaException("Não foi possível abrir o banco de dados \"" + caminhoBanco() + "\".", e);
            }
        }
    }

    public static String caminhoBanco() {
        return System.getProperty(PROPRIEDADE_BANCO, "petstay.db");
    }

    public static synchronized void fechar() {
        if (fabrica != null && fabrica.isOpen()) {
            fabrica.close();
        }
        fabrica = null;
    }

    /**
     * Executa a operação em uma única transação. Qualquer exceção provoca rollback,
     * de modo que nenhum registro parcial fica gravado.
     */
    public static <R> R executarEmTransacao(Function<EntityManager, R> operacao) {
        EntityManager em = criarEntityManager();
        EntityTransaction transacao = em.getTransaction();
        try {
            transacao.begin();
            R resultado = operacao.apply(em);
            transacao.commit();
            return resultado;
        } catch (PersistenceException e) {
            desfazer(transacao);
            throw new PersistenciaException(traduzir(e), e);
        } catch (RuntimeException e) {
            desfazer(transacao);
            throw e;
        } finally {
            em.close();
        }
    }

    /** Executa uma consulta (somente leitura), sem abrir transação. */
    public static <R> R executarConsulta(Function<EntityManager, R> consulta) {
        EntityManager em = criarEntityManager();
        try {
            return consulta.apply(em);
        } catch (PersistenceException e) {
            throw new PersistenciaException(traduzir(e), e);
        } finally {
            em.close();
        }
    }

    private static EntityManager criarEntityManager() {
        if (fabrica == null) {
            inicializar();
        }
        return fabrica.createEntityManager();
    }

    private static void desfazer(EntityTransaction transacao) {
        if (transacao.isActive()) {
            transacao.rollback();
        }
    }

    /** Converte mensagens técnicas do SQLite em mensagens compreensíveis. */
    static String traduzir(Throwable erro) {
        String detalhes = mensagensDaCadeia(erro).toUpperCase();
        if (detalhes.contains("UNIQUE")) {
            return "Já existe um registro com esses dados. Verifique os campos que não podem se repetir.";
        }
        if (detalhes.contains("FOREIGN KEY")) {
            return "O registro está vinculado a outros dados e não pode ser removido ou alterado.";
        }
        if (detalhes.contains("BUSY") || detalhes.contains("LOCKED")) {
            return "O banco de dados está ocupado. Tente novamente em alguns instantes.";
        }
        if (detalhes.contains("NOT NULL")) {
            return "Há campos obrigatórios sem preenchimento.";
        }
        return "Não foi possível concluir a operação no banco de dados.";
    }

    private static String mensagensDaCadeia(Throwable erro) {
        StringBuilder sb = new StringBuilder();
        for (Throwable atual = erro; atual != null; atual = atual.getCause()) {
            sb.append(atual.getMessage()).append(' ');
            if (atual.getCause() == atual) {
                break;
            }
        }
        return sb.toString();
    }
}
