package br.com.petstay.repository;

import br.com.petstay.model.Reserva;
import br.com.petstay.model.StatusReserva;
import br.com.petstay.persistencia.JPAUtil;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class ReservaRepository extends RepositorioBase<Reserva> {

    /** Busca a reserva com pet, tutor, acomodação e serviços em uma única consulta. */
    private static final String CONSULTA_COMPLETA = """
            select distinct r from Reserva r
              join fetch r.pet p
              join fetch p.tutor
              join fetch r.acomodacao
              left join fetch r.itens i
              left join fetch i.servico
            """;

    public ReservaRepository() {
        super(Reserva.class);
    }

    @Override
    protected String consultaListagem() {
        return CONSULTA_COMPLETA + " order by r.dataEntrada desc, r.id desc";
    }

    public Optional<Reserva> buscarCompleta(Long id) {
        return JPAUtil.executarConsulta(em -> em
                .createQuery(CONSULTA_COMPLETA + " where r.id = :id", Reserva.class)
                .setParameter("id", id)
                .getResultStream()
                .findFirst());
    }

    /** Reservas que ocupam acomodação (reservadas ou em andamento) e se sobrepõem ao período. */
    public List<Reserva> listarAtivasNoPeriodo(LocalDate entrada, LocalDate saida, Long idIgnorado) {
        return JPAUtil.executarConsulta(em -> em.createQuery("""
                        select r from Reserva r join fetch r.pet join fetch r.acomodacao
                        where r.status in :status
                          and r.dataEntrada < :saida and r.dataSaida > :entrada
                          and r.id <> :id
                        """, Reserva.class)
                .setParameter("status", StatusReserva.OCUPAM_ACOMODACAO)
                .setParameter("entrada", entrada)
                .setParameter("saida", saida)
                .setParameter("id", idIgnorado == null ? -1L : idIgnorado)
                .getResultList());
    }

    public void alterarStatus(Long id, StatusReserva novoStatus) {
        JPAUtil.executarEmTransacao(em -> {
            Reserva reserva = em.find(Reserva.class, id);
            reserva.setStatus(novoStatus);
            if (novoStatus == StatusReserva.EM_ANDAMENTO) {
                reserva.setDataCheckIn(LocalDateTime.now());
            } else if (novoStatus == StatusReserva.FINALIZADA) {
                reserva.setDataCheckOut(LocalDateTime.now());
            }
            return null;
        });
    }

    public long contarPorPet(Long petId) {
        return contarPor("r.pet.id", petId);
    }

    public long contarPorTutor(Long tutorId) {
        return contarPor("r.pet.tutor.id", tutorId);
    }

    public long contarPorAcomodacao(Long acomodacaoId) {
        return contarPor("r.acomodacao.id", acomodacaoId);
    }

    public long contarItensComServico(Long servicoId) {
        return JPAUtil.executarConsulta(em -> em
                .createQuery("select count(i) from ItemReserva i where i.servico.id = :id", Long.class)
                .setParameter("id", servicoId)
                .getSingleResult());
    }

    private long contarPor(String caminho, Long id) {
        return JPAUtil.executarConsulta(em -> em
                .createQuery("select count(r) from Reserva r where " + caminho + " = :id", Long.class)
                .setParameter("id", id)
                .getSingleResult());
    }
}
