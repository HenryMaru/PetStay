package br.com.petstay.util;

import br.com.petstay.persistencia.PersistenciaException;
import br.com.petstay.service.NegocioException;
import br.com.petstay.service.ValidacaoException;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Executa ações da interface tratando as exceções de forma padronizada,
 * para que nenhum erro encerre a aplicação.
 */
public final class TratadorErros {

    private static final Logger LOG = Logger.getLogger(TratadorErros.class.getName());

    private TratadorErros() {
    }

    /** @return true se a ação foi concluída sem erros */
    public static boolean executar(Runnable acao) {
        try {
            acao.run();
            return true;
        } catch (ValidacaoException e) {
            Alertas.aviso("Verifique os dados informados", e.getMessage());
        } catch (NegocioException e) {
            Alertas.aviso("Operação não permitida", e.getMessage());
        } catch (PersistenciaException e) {
            LOG.log(Level.WARNING, "Falha de persistência", e);
            Alertas.erro("Erro no banco de dados", e.getMessage() + "\nNenhuma alteração foi gravada.");
        } catch (RuntimeException e) {
            tratarInesperado(e);
        }
        return false;
    }

    public static void tratarInesperado(Throwable erro) {
        LOG.log(Level.SEVERE, "Erro inesperado", erro);
        Alertas.erro("Erro inesperado", "Ocorreu um erro inesperado, mas a aplicação continua funcionando.\n\nDetalhes: "
                + (erro.getMessage() != null ? erro.getMessage() : erro.getClass().getSimpleName()));
    }
}
