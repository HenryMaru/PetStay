package br.com.petstay;

import br.com.petstay.model.Acomodacao;
import br.com.petstay.model.ItemReserva;
import br.com.petstay.model.Pet;
import br.com.petstay.model.Reserva;
import br.com.petstay.model.Servico;
import br.com.petstay.model.StatusReserva;
import br.com.petstay.model.Tutor;
import br.com.petstay.persistencia.JPAUtil;
import br.com.petstay.service.AcomodacaoService;
import br.com.petstay.service.DadosIniciaisService;
import br.com.petstay.service.DashboardService;
import br.com.petstay.service.NegocioException;
import br.com.petstay.service.PetService;
import br.com.petstay.service.ReservaService;
import br.com.petstay.service.ServicoService;
import br.com.petstay.service.TutorService;
import br.com.petstay.service.ValidacaoException;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Testes de integração com um banco SQLite temporário.
 */
class ReservaServiceTest {

    private static Path banco;
    private final ReservaService reservaService = new ReservaService();
    private final PetService petService = new PetService();

    @BeforeAll
    static void prepararBanco() throws IOException {
        banco = Files.createTempFile("petstay-teste", ".db");
        System.setProperty("petstay.db", banco.toString());
        JPAUtil.inicializar();
        new DadosIniciaisService().popularSeNecessario();
    }

    @AfterAll
    static void removerBanco() throws IOException {
        JPAUtil.fechar();
        Files.deleteIfExists(banco);
    }

    @Test
    void dadosIniciaisSaoPersistidosERecuperados() {
        assertEquals(4, new TutorService().contar());
        List<Reserva> reservas = reservaService.listarTodas();
        assertFalse(reservas.isEmpty());
        Reserva emAndamento = reservas.stream().filter(r -> r.getStatus() == StatusReserva.EM_ANDAMENTO).findFirst().orElseThrow();
        assertTrue(emAndamento.getValorTotal().signum() > 0);
        assertEquals(DashboardService.MESES_GRAFICO, new DashboardService().calcular().faturamentoPorMes().size());
    }

    @Test
    void salvaReservaComServicosNaMesmaTransacao() {
        Pet rex = caoPorNome("Rex");
        LocalDate entrada = LocalDate.now().plusDays(30);
        LocalDate saida = entrada.plusDays(3);
        Acomodacao acomodacao = reservaService.listarAcomodacoesDisponiveis(rex, entrada, saida, null).get(0);
        Servico banho = new ServicoService().listarAtivos().stream().filter(s -> s.getNome().equals("Banho")).findFirst().orElseThrow();

        Reserva reserva = novaReserva(rex, acomodacao, entrada, saida);
        reserva.adicionarItem(new ItemReserva(banho, 2));
        Reserva salva = reservaService.salvar(reserva, null);

        assertEquals(1, salva.getItens().size());
        BigDecimal esperado = acomodacao.getValorDiaria().multiply(BigDecimal.valueOf(3)).add(banho.getPreco().multiply(BigDecimal.valueOf(2)));
        assertEquals(0, esperado.compareTo(salva.getValorTotal()));

        // A mesma acomodação não pode ser reservada novamente no período
        Reserva conflitante = novaReserva(caoPorNome("Thor"), acomodacao, entrada.plusDays(1), saida.plusDays(1));
        assertThrows(NegocioException.class, () -> reservaService.salvar(conflitante, null));
        assertFalse(reservaService.listarAcomodacoesDisponiveis(rex, entrada, saida, null).contains(acomodacao));
    }

    @Test
    void naoHospedaGatosNemAcomodacaoDePorteMenor() {
        Pet luna = petService.listarTodos().stream().filter(p -> p.getNome().equals("Luna")).findFirst().orElseThrow();
        Pet thor = caoPorNome("Thor");
        Acomodacao pequena = new AcomodacaoService().listarAtivas().stream()
                .filter(a -> a.getIdentificacao().equals("Baia P-02")).findFirst().orElseThrow();
        LocalDate entrada = LocalDate.now().plusDays(40);

        ValidacaoException erro = assertThrows(ValidacaoException.class,
                () -> reservaService.salvar(novaReserva(luna, pequena, entrada, entrada.plusDays(2)), null));
        assertTrue(erro.getMessage().contains("apenas cães"));
        assertThrows(ValidacaoException.class,
                () -> reservaService.salvar(novaReserva(thor, pequena, entrada, entrada.plusDays(2)), null));
    }

    @Test
    void transacaoComFalhaFazRollback() {
        long antes = new TutorService().contar();
        assertThrows(IllegalStateException.class, () -> JPAUtil.executarEmTransacao(em -> {
            em.persist(new Tutor("Teste Rollback", "628.194.821-12", "(51) 99999-0000", null, null));
            em.flush();
            throw new IllegalStateException("falha simulada");
        }));
        assertEquals(antes, new TutorService().contar());
    }

    @Test
    void naoPermiteCpfDuplicado() {
        Tutor duplicado = new Tutor("Outra Pessoa", "526.018.159-06", "(51) 99999-1111", null, null);
        assertThrows(ValidacaoException.class, () -> new TutorService().salvar(duplicado));
    }

    @Test
    void editarTutorNaoRemoveSeusPets() {
        TutorService tutorService = new TutorService();
        Tutor original = tutorService.listarTodos().stream().filter(t -> t.getNome().startsWith("Mariana")).findFirst().orElseThrow();
        int petsAntes = petService.listarPorTutor(original.getId()).size();

        // A tela monta um novo objeto com o mesmo id (como em TutorController.montarEntidade)
        Tutor editado = new Tutor("Mariana Costa Silva", original.getCpf(), original.getTelefone(), original.getEmail(), null);
        editado.setId(original.getId());
        editado.setDataCadastro(original.getDataCadastro());
        tutorService.salvar(editado);

        assertEquals(petsAntes, petService.listarPorTutor(original.getId()).size());
        assertTrue(tutorService.listarTodos().stream().anyMatch(t -> t.getNome().equals("Mariana Costa Silva")));
    }

    @Test
    void editarReservaSubstituiOsServicos() {
        Reserva original = reservaService.listarTodas().stream()
                .filter(r -> r.getStatus() == StatusReserva.EM_ANDAMENTO && r.getItens().size() == 2)
                .findFirst().orElseThrow();
        Servico adestramento = new ServicoService().listarAtivos().stream()
                .filter(s -> s.getNome().startsWith("Adestramento")).findFirst().orElseThrow();

        // Mesmo procedimento do formulário: nova instância, mantém 1 item e adiciona outro
        Reserva editada = novaReserva(original.getPet(), original.getAcomodacao(), original.getDataEntrada(), original.getDataSaida().plusDays(1));
        editada.setId(original.getId());
        editada.setStatus(original.getStatus());
        editada.setDataCriacao(original.getDataCriacao());
        editada.setValorDiaria(original.getValorDiaria());
        editada.adicionarItem(original.getItens().get(0).copiar());
        editada.adicionarItem(new ItemReserva(adestramento, 1));
        Reserva salva = reservaService.salvar(editada, original);

        assertEquals(2, salva.getItens().size());
        assertTrue(salva.getItens().stream().anyMatch(i -> i.getServico().equals(adestramento)));
        assertEquals(original.getQuantidadeDiarias() + 1, salva.getQuantidadeDiarias());
    }

    private Pet caoPorNome(String nome) {
        return petService.listarCaes().stream().filter(p -> p.getNome().equals(nome)).findFirst().orElseThrow();
    }

    private static Reserva novaReserva(Pet pet, Acomodacao acomodacao, LocalDate entrada, LocalDate saida) {
        Reserva reserva = new Reserva();
        reserva.setPet(pet);
        reserva.setAcomodacao(acomodacao);
        reserva.setDataEntrada(entrada);
        reserva.setDataSaida(saida);
        return reserva;
    }
}
