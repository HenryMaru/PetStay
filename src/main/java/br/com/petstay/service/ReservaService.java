package br.com.petstay.service;

import br.com.petstay.model.Acomodacao;
import br.com.petstay.model.Pet;
import br.com.petstay.model.Reserva;
import br.com.petstay.model.StatusReserva;
import br.com.petstay.repository.AcomodacaoRepository;
import br.com.petstay.repository.ReservaRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Regras do fluxo principal: reserva de hospedagem, check-in, check-out e cancelamento.
 */
public class ReservaService {

    public static final int MAXIMO_DIARIAS = 60;

    private final ReservaRepository reservaRepository = new ReservaRepository();
    private final AcomodacaoRepository acomodacaoRepository = new AcomodacaoRepository();

    public List<Reserva> listarTodas() {
        return reservaRepository.listarTodos();
    }

    /**
     * Acomodações ativas que comportam o porte do pet e estão livres no período.
     */
    public List<Acomodacao> listarAcomodacoesDisponiveis(Pet pet, LocalDate entrada, LocalDate saida, Long reservaIgnorada) {
        if (pet == null || Reserva.calcularDiarias(entrada, saida) == 0) {
            return List.of();
        }
        Set<Long> ocupadas = reservaRepository.listarAtivasNoPeriodo(entrada, saida, reservaIgnorada).stream()
                .map(reserva -> reserva.getAcomodacao().getId())
                .collect(Collectors.toSet());

        return acomodacaoRepository.listarTodos().stream()
                .filter(Acomodacao::isAtiva)
                .filter(acomodacao -> acomodacao.comporta(pet))
                .filter(acomodacao -> !ocupadas.contains(acomodacao.getId()))
                .sorted(Comparator.comparing(Acomodacao::getPorteMaximo)
                        .thenComparing(Acomodacao::getValorDiaria)
                        .thenComparing(Acomodacao::getIdentificacao))
                .toList();
    }

    /**
     * Valida e grava a reserva e todos os seus serviços em uma única transação.
     *
     * @param original reserva antes da edição (null para nova reserva)
     */
    public Reserva salvar(Reserva reserva, Reserva original) {
        validar(reserva, original);
        boolean mudouAcomodacao = original == null || !Objects.equals(original.getAcomodacao(), reserva.getAcomodacao());
        if (mudouAcomodacao) {
            reserva.setValorDiaria(reserva.getAcomodacao().getValorDiaria());
        }
        Reserva salva = reservaRepository.salvar(reserva);
        return reservaRepository.buscarCompleta(salva.getId()).orElse(salva);
    }

    private void validar(Reserva reserva, Reserva original) {
        Pet pet = reserva.getPet();
        Acomodacao acomodacao = reserva.getAcomodacao();
        LocalDate entrada = reserva.getDataEntrada();
        LocalDate saida = reserva.getDataSaida();
        long diarias = reserva.getQuantidadeDiarias();

        Validador validador = new Validador()
                .obrigatorio(pet, "Pet")
                .obrigatorio(acomodacao, "Acomodação")
                .obrigatorio(entrada, "Data de entrada")
                .obrigatorio(saida, "Data de saída")
                .se(pet != null && !pet.isCao(), "O hotel recebe apenas cães. " + (pet != null ? pet.getNome() : "") + " não é um cão.")
                .se(acomodacao != null && pet != null && !acomodacao.comporta(pet),
                        "A acomodação escolhida não comporta pets de porte " + (pet != null ? pet.getPorte() : "") + ".")
                .se(acomodacao != null && !acomodacao.isAtiva(), "A acomodação escolhida está inativa.")
                .se(entrada != null && saida != null && diarias == 0, "A data de saída deve ser posterior à data de entrada.")
                .se(diarias > MAXIMO_DIARIAS, "A hospedagem pode ter no máximo " + MAXIMO_DIARIAS + " diárias.")
                .se(original == null && entrada != null && entrada.isBefore(LocalDate.now()),
                        "A data de entrada de uma nova reserva não pode estar no passado.")
                .se(original != null && !original.getStatus().ocupaAcomodacao(),
                        "Reservas finalizadas ou canceladas não podem ser alteradas.")
                .se(reserva.getItens().stream().anyMatch(item -> item.getQuantidade() <= 0),
                        "A quantidade de cada serviço deve ser maior que zero.");
        validador.validar();

        List<Reserva> conflitos = reservaRepository.listarAtivasNoPeriodo(entrada, saida, reserva.getId());
        conflitos.stream()
                .filter(outra -> outra.getAcomodacao().equals(acomodacao))
                .findFirst()
                .ifPresent(outra -> {
                    throw new NegocioException("A acomodação " + acomodacao.getIdentificacao()
                            + " já está reservada para " + outra.getPet().getNome() + " nesse período.");
                });
        conflitos.stream()
                .filter(outra -> outra.getPet().equals(pet))
                .findFirst()
                .ifPresent(outra -> {
                    throw new NegocioException(pet.getNome() + " já possui a reserva #" + outra.getId()
                            + " que coincide com esse período.");
                });
    }

    public void realizarCheckIn(Reserva reserva) {
        exigirStatus(reserva, StatusReserva.RESERVADA, "Somente reservas com status \"Reservada\" podem fazer check-in.");
        if (LocalDate.now().isBefore(reserva.getDataEntrada())) {
            throw new NegocioException("O check-in só pode ser feito a partir da data de entrada da reserva.");
        }
        reservaRepository.alterarStatus(reserva.getId(), StatusReserva.EM_ANDAMENTO);
    }

    public void realizarCheckOut(Reserva reserva) {
        exigirStatus(reserva, StatusReserva.EM_ANDAMENTO, "Somente pets hospedados podem fazer check-out.");
        reservaRepository.alterarStatus(reserva.getId(), StatusReserva.FINALIZADA);
    }

    public void cancelar(Reserva reserva) {
        exigirStatus(reserva, StatusReserva.RESERVADA, "Somente reservas que ainda não começaram podem ser canceladas.");
        reservaRepository.alterarStatus(reserva.getId(), StatusReserva.CANCELADA);
    }

    public void excluir(Reserva reserva) {
        if (reserva.getStatus() == StatusReserva.EM_ANDAMENTO) {
            throw new NegocioException("Não é possível excluir uma hospedagem em andamento. Faça o check-out antes.");
        }
        reservaRepository.excluir(reserva.getId());
    }

    public Reserva recarregar(Reserva reserva) {
        return reservaRepository.buscarCompleta(reserva.getId())
                .orElseThrow(() -> new NegocioException("A reserva não existe mais."));
    }

    /** Soma o valor total de uma lista de reservas. */
    public static BigDecimal somarTotal(List<Reserva> reservas) {
        return reservas.stream()
                .map(Reserva::getValorTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static void exigirStatus(Reserva reserva, StatusReserva esperado, String mensagem) {
        if (reserva.getStatus() != esperado) {
            throw new NegocioException(mensagem);
        }
    }
}
