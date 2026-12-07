package br.com.petstay.repository;

import br.com.petstay.model.Agendamento;
import br.com.petstay.model.StatusAgendamento;
import br.com.petstay.persistencia.JPAUtil;

import java.time.LocalDateTime;
import java.util.List;

public class AgendamentoRepository extends RepositorioBase<Agendamento> {

    public AgendamentoRepository() {
        super(Agendamento.class);
    }

    @Override
    protected String consultaListagem() {
        return """
                select a from Agendamento a
                  join fetch a.pet p join fetch p.tutor join fetch a.servico
                order by a.dataHora desc
                """;
    }

    /** Agendamentos ativos (não cancelados) no mesmo horário, exceto o próprio. */
    public List<Agendamento> listarNoHorario(LocalDateTime dataHora, Long idIgnorado) {
        return JPAUtil.executarConsulta(em -> em.createQuery("""
                        select a from Agendamento a join fetch a.pet
                        where a.dataHora = :dataHora and a.status <> :cancelado and a.id <> :id
                        """, Agendamento.class)
                .setParameter("dataHora", dataHora)
                .setParameter("cancelado", StatusAgendamento.CANCELADO)
                .setParameter("id", idIgnorado == null ? -1L : idIgnorado)
                .getResultList());
    }

    public void alterarStatus(Long id, StatusAgendamento novoStatus) {
        JPAUtil.executarEmTransacao(em -> {
            em.find(Agendamento.class, id).setStatus(novoStatus);
            return null;
        });
    }

    public long contarPorPet(Long petId) {
        return contarPor("a.pet.id", petId);
    }

    public long contarPorTutor(Long tutorId) {
        return contarPor("a.pet.tutor.id", tutorId);
    }

    public long contarPorServico(Long servicoId) {
        return contarPor("a.servico.id", servicoId);
    }

    private long contarPor(String caminho, Long id) {
        return JPAUtil.executarConsulta(em -> em
                .createQuery("select count(a) from Agendamento a where " + caminho + " = :id", Long.class)
                .setParameter("id", id)
                .getSingleResult());
    }
}
