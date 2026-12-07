package br.com.petstay.service;

import br.com.petstay.model.Acomodacao;
import br.com.petstay.model.Agendamento;
import br.com.petstay.model.Reserva;
import br.com.petstay.model.StatusAgendamento;
import br.com.petstay.model.StatusReserva;
import br.com.petstay.repository.AcomodacaoRepository;
import br.com.petstay.repository.AgendamentoRepository;
import br.com.petstay.repository.PetRepository;
import br.com.petstay.repository.ReservaRepository;
import br.com.petstay.repository.TutorRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Calcula os indicadores do painel a partir das reservas e agendamentos,
 * utilizando Streams para agrupar, filtrar e totalizar os dados.
 */
public class DashboardService {

    public static final int MESES_GRAFICO = 6;

    private final ReservaRepository reservaRepository = new ReservaRepository();
    private final AgendamentoRepository agendamentoRepository = new AgendamentoRepository();
    private final AcomodacaoRepository acomodacaoRepository = new AcomodacaoRepository();
    private final TutorRepository tutorRepository = new TutorRepository();
    private final PetRepository petRepository = new PetRepository();

    public record Indicadores(
            long totalTutores,
            long totalPets,
            long hospedesAtuais,
            long acomodacoesAtivas,
            BigDecimal faturamentoMes,
            Map<StatusReserva, Long> reservasPorStatus,
            Map<YearMonth, BigDecimal> faturamentoPorMes,
            List<String> movimentacaoHoje,
            List<Agendamento> agendaHoje) {

        public double taxaOcupacao() {
            return acomodacoesAtivas == 0 ? 0 : (double) hospedesAtuais / acomodacoesAtivas;
        }
    }

    public Indicadores calcular() {
        LocalDate hoje = LocalDate.now();
        List<Reserva> reservas = reservaRepository.listarTodos();
        List<Agendamento> agendamentos = agendamentoRepository.listarTodos();

        long hospedes = reservas.stream().filter(r -> r.getStatus() == StatusReserva.EM_ANDAMENTO).count();
        long acomodacoesAtivas = acomodacaoRepository.listarTodos().stream().filter(Acomodacao::isAtiva).count();

        Map<YearMonth, BigDecimal> faturamento = faturamentoPorMes(reservas, agendamentos, YearMonth.from(hoje));

        return new Indicadores(
                tutorRepository.contar(),
                petRepository.contar(),
                hospedes,
                acomodacoesAtivas,
                faturamento.getOrDefault(YearMonth.from(hoje), BigDecimal.ZERO),
                reservasPorStatus(reservas),
                faturamento,
                movimentacaoDoDia(reservas, hoje),
                agendamentos.stream()
                        .filter(a -> a.getDataHora().toLocalDate().equals(hoje))
                        .filter(a -> a.getStatus() != StatusAgendamento.CANCELADO)
                        .sorted(Comparator.comparing(Agendamento::getDataHora))
                        .toList());
    }

    private Map<StatusReserva, Long> reservasPorStatus(List<Reserva> reservas) {
        return reservas.stream().collect(Collectors.groupingBy(Reserva::getStatus,
                () -> new EnumMap<>(StatusReserva.class), Collectors.counting()));
    }

    /**
     * Receita dos últimos meses: hospedagens finalizadas (pelo mês de saída)
     * somadas aos atendimentos concluídos do pet shop.
     */
    private Map<YearMonth, BigDecimal> faturamentoPorMes(List<Reserva> reservas, List<Agendamento> agendamentos, YearMonth atual) {
        Map<YearMonth, BigDecimal> receitaReservas = reservas.stream()
                .filter(r -> r.getStatus() == StatusReserva.FINALIZADA)
                .collect(Collectors.groupingBy(r -> YearMonth.from(r.getDataSaida()),
                        Collectors.reducing(BigDecimal.ZERO, Reserva::getValorTotal, BigDecimal::add)));

        Map<YearMonth, BigDecimal> receitaPetShop = agendamentos.stream()
                .filter(a -> a.getStatus() == StatusAgendamento.CONCLUIDO)
                .collect(Collectors.groupingBy(a -> YearMonth.from(a.getDataHora()),
                        Collectors.reducing(BigDecimal.ZERO, Agendamento::getValor, BigDecimal::add)));

        return Stream.iterate(atual.minusMonths(MESES_GRAFICO - 1L), mes -> mes.plusMonths(1))
                .limit(MESES_GRAFICO)
                .collect(Collectors.toMap(Function.identity(),
                        mes -> receitaReservas.getOrDefault(mes, BigDecimal.ZERO)
                                .add(receitaPetShop.getOrDefault(mes, BigDecimal.ZERO)),
                        BigDecimal::add, LinkedHashMap::new));
    }

    private List<String> movimentacaoDoDia(List<Reserva> reservas, LocalDate hoje) {
        Stream<String> entradas = reservas.stream()
                .filter(r -> r.getStatus() == StatusReserva.RESERVADA && r.getDataEntrada().equals(hoje))
                .map(r -> "Check-in: " + r.getPet().getNome() + " → " + r.getAcomodacao().getIdentificacao());
        Stream<String> saidas = reservas.stream()
                .filter(r -> r.getStatus() == StatusReserva.EM_ANDAMENTO && !r.getDataSaida().isAfter(hoje))
                .map(r -> "Check-out: " + r.getPet().getNome() + " (" + r.getPet().getTutor().getNome() + ")");
        return Stream.concat(entradas, saidas).toList();
    }
}
