package br.com.petstay.service;

import br.com.petstay.model.Agendamento;
import br.com.petstay.model.StatusAgendamento;
import br.com.petstay.repository.AgendamentoRepository;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Stream;

/**
 * Agenda do pet shop. A equipe possui dois profissionais, portanto cada
 * horário comporta no máximo dois atendimentos.
 */
public class AgendamentoService extends CrudService<Agendamento> {

    public static final int ATENDIMENTOS_POR_HORARIO = 2;
    public static final LocalTime ABERTURA = LocalTime.of(8, 0);
    public static final LocalTime ULTIMO_HORARIO = LocalTime.of(17, 30);

    private final AgendamentoRepository agendamentoRepository;

    public AgendamentoService() {
        this(new AgendamentoRepository());
    }

    private AgendamentoService(AgendamentoRepository repositorio) {
        super(repositorio);
        this.agendamentoRepository = repositorio;
    }

    /** Horários de atendimento de 30 em 30 minutos. */
    public static List<LocalTime> horariosDisponiveis() {
        return Stream.iterate(ABERTURA, hora -> !hora.isAfter(ULTIMO_HORARIO), hora -> hora.plusMinutes(30)).toList();
    }

    @Override
    public Agendamento salvar(Agendamento agendamento) {
        if (agendamento.getServico() != null && agendamento.getValor() == null) {
            agendamento.setValor(agendamento.getServico().getPreco());
        }
        return super.salvar(agendamento);
    }

    @Override
    protected void validar(Agendamento agendamento) {
        LocalDateTime dataHora = agendamento.getDataHora();
        new Validador()
                .obrigatorio(agendamento.getPet(), "Pet")
                .obrigatorio(agendamento.getServico(), "Serviço")
                .obrigatorio(dataHora, "Data e horário")
                .se(agendamento.getServico() != null && !agendamento.getServico().isAtivo(),
                        "O serviço escolhido está inativo.")
                .se(agendamento.getId() == null && dataHora != null && dataHora.isBefore(LocalDateTime.now()),
                        "Não é possível agendar para uma data/horário que já passou.")
                .se(agendamento.getStatus() != StatusAgendamento.AGENDADO,
                        "Somente agendamentos com status \"Agendado\" podem ser alterados.")
                .se(dataHora != null && (dataHora.toLocalTime().isBefore(ABERTURA) || dataHora.toLocalTime().isAfter(ULTIMO_HORARIO)),
                        "O pet shop atende das " + ABERTURA + " às " + ULTIMO_HORARIO + ".")
                .validar();

        List<Agendamento> noMesmoHorario = agendamentoRepository.listarNoHorario(dataHora, agendamento.getId());
        if (noMesmoHorario.stream().anyMatch(outro -> outro.getPet().equals(agendamento.getPet()))) {
            throw new NegocioException(agendamento.getPet().getNome() + " já possui um atendimento nesse horário.");
        }
        if (noMesmoHorario.size() >= ATENDIMENTOS_POR_HORARIO) {
            throw new NegocioException("Horário lotado: já existem " + noMesmoHorario.size()
                    + " atendimentos marcados. Escolha outro horário.");
        }
    }

    public void concluir(Agendamento agendamento) {
        alterarStatus(agendamento, StatusAgendamento.CONCLUIDO);
    }

    public void cancelar(Agendamento agendamento) {
        alterarStatus(agendamento, StatusAgendamento.CANCELADO);
    }

    private void alterarStatus(Agendamento agendamento, StatusAgendamento novoStatus) {
        if (agendamento.getStatus() != StatusAgendamento.AGENDADO) {
            throw new NegocioException("Este agendamento já foi " + agendamento.getStatus().toString().toLowerCase() + ".");
        }
        agendamentoRepository.alterarStatus(agendamento.getId(), novoStatus);
        agendamento.setStatus(novoStatus);
    }
}
