package br.com.petstay.service;

import br.com.petstay.model.Acomodacao;
import br.com.petstay.model.Agendamento;
import br.com.petstay.model.Especie;
import br.com.petstay.model.ItemReserva;
import br.com.petstay.model.Perfil;
import br.com.petstay.model.Pet;
import br.com.petstay.model.Porte;
import br.com.petstay.model.Reserva;
import br.com.petstay.model.Servico;
import br.com.petstay.model.StatusAgendamento;
import br.com.petstay.model.StatusReserva;
import br.com.petstay.model.Tutor;
import br.com.petstay.model.Usuario;
import br.com.petstay.persistencia.JPAUtil;
import br.com.petstay.repository.UsuarioRepository;
import jakarta.persistence.EntityManager;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * Popula o banco na primeira execução com usuários e dados de demonstração.
 * Todos os registros são gravados em uma única transação: se algo falhar,
 * nada é gravado.
 */
public class DadosIniciaisService {

    private final UsuarioRepository usuarioRepository = new UsuarioRepository();

    public void popularSeNecessario() {
        if (usuarioRepository.contar() > 0) {
            return;
        }
        JPAUtil.executarEmTransacao(em -> {
            criarUsuarios(em);
            List<Servico> servicos = criarServicos(em);
            List<Acomodacao> acomodacoes = criarAcomodacoes(em);
            List<Pet> pets = criarTutoresEPets(em);
            criarReservas(em, pets, acomodacoes, servicos);
            criarAgendamentos(em, pets, servicos);
            return null;
        });
    }

    private void criarUsuarios(EntityManager em) {
        em.persist(novoUsuario("admin", "Administrador", "admin123", Perfil.ADMINISTRADOR));
        em.persist(novoUsuario("atendente", "Atendente", "atende123", Perfil.ATENDENTE));
    }

    private Usuario novoUsuario(String login, String nome, String senha, Perfil perfil) {
        String salt = SenhaUtil.gerarSalt();
        return new Usuario(login, nome, SenhaUtil.gerarHash(senha, salt), salt, perfil);
    }

    private List<Servico> criarServicos(EntityManager em) {
        List<Servico> servicos = List.of(
                new Servico("Banho", "Banho com shampoo neutro, secagem e perfume.", valor("55.00"), 60),
                new Servico("Banho e Tosa", "Banho completo com tosa higiênica ou na máquina.", valor("90.00"), 90),
                new Servico("Tosa na Tesoura", "Tosa artesanal feita na tesoura.", valor("110.00"), 120),
                new Servico("Hidratação de Pelos", "Hidratação profunda para pelos ressecados.", valor("40.00"), 30),
                new Servico("Passeio", "Passeio de 30 minutos com monitor.", valor("25.00"), 30),
                new Servico("Adestramento Básico", "Sessão de adestramento com comandos básicos.", valor("80.00"), 60),
                new Servico("Corte de Unhas", "Corte e lixamento das unhas.", valor("20.00"), 15));
        servicos.forEach(em::persist);
        return servicos;
    }

    private List<Acomodacao> criarAcomodacoes(EntityManager em) {
        List<Acomodacao> acomodacoes = List.of(
                new Acomodacao("Baia P-01", Porte.PEQUENO, valor("70.00"), "Baia climatizada para cães pequenos."),
                new Acomodacao("Baia P-02", Porte.PEQUENO, valor("70.00"), "Baia climatizada para cães pequenos."),
                new Acomodacao("Baia M-01", Porte.MEDIO, valor("90.00"), "Baia com cama e área coberta."),
                new Acomodacao("Baia M-02", Porte.MEDIO, valor("90.00"), "Baia com cama e área coberta."),
                new Acomodacao("Suíte G-01", Porte.GRANDE, valor("120.00"), "Suíte ampla com solário."),
                new Acomodacao("Suíte Luxo", Porte.GRANDE, valor("180.00"), "Suíte com câmera para o tutor e TV."));
        acomodacoes.forEach(em::persist);
        return acomodacoes;
    }

    private List<Pet> criarTutoresEPets(EntityManager em) {
        Tutor ana = new Tutor("Ana Paula Souza", "526.018.159-06", "(51) 99876-1234", "ana.souza@email.com", "Rua das Flores, 120 - Centro");
        Tutor carlos = new Tutor("Carlos Eduardo Lima", "083.016.613-05", "(51) 98765-4321", "carlos.lima@email.com", "Av. Brasil, 845 - São João");
        Tutor mariana = new Tutor("Mariana Costa", "186.091.390-34", "(51) 3333-2211", "mariana.costa@email.com", "Rua Ipiranga, 50 - Bela Vista");
        Tutor roberto = new Tutor("Roberto Almeida", "996.030.824-30", "(51) 99111-2233", null, "Rua Sete de Setembro, 77");
        LocalDate hoje = LocalDate.now();

        List<Pet> pets = List.of(
                novoPet(ana, "Thor", Especie.CAO, "Golden Retriever", Porte.GRANDE, hoje.minusYears(4), 32.5),
                novoPet(ana, "Mel", Especie.CAO, "Shih Tzu", Porte.PEQUENO, hoje.minusYears(2).minusMonths(3), 6.1),
                novoPet(carlos, "Bob", Especie.CAO, "Vira-lata", Porte.MEDIO, hoje.minusYears(6), 14.0),
                novoPet(carlos, "Luna", Especie.GATO, "Siamês", Porte.PEQUENO, hoje.minusYears(3), 4.2),
                novoPet(mariana, "Pipoca", Especie.CAO, "Poodle", Porte.PEQUENO, hoje.minusMonths(10), 4.8),
                novoPet(roberto, "Rex", Especie.CAO, "Pastor Alemão", Porte.GRANDE, hoje.minusYears(5), 38.0));

        List.of(ana, carlos, mariana, roberto).forEach(em::persist);
        pets.forEach(em::persist);
        return pets;
    }

    private Pet novoPet(Tutor tutor, String nome, Especie especie, String raca, Porte porte, LocalDate nascimento, double peso) {
        Pet pet = new Pet(nome, especie, raca, porte, nascimento, peso, tutor);
        tutor.adicionarPet(pet);
        return pet;
    }

    private void criarReservas(EntityManager em, List<Pet> pets, List<Acomodacao> acomodacoes, List<Servico> servicos) {
        LocalDate hoje = LocalDate.now();
        Pet thor = pets.get(0);
        Pet mel = pets.get(1);
        Pet bob = pets.get(2);
        Pet pipoca = pets.get(4);
        Pet rex = pets.get(5);
        Servico banho = servicos.get(0);
        Servico passeio = servicos.get(4);
        Servico adestramento = servicos.get(5);

        // Histórico finalizado nos meses anteriores (alimenta o gráfico de faturamento)
        for (int mes = 5; mes >= 1; mes--) {
            LocalDate entrada = hoje.minusMonths(mes).withDayOfMonth(5 + mes);
            persistirReserva(em, rex, acomodacoes.get(4), entrada, entrada.plusDays(2 + mes), StatusReserva.FINALIZADA,
                    new ItemReserva(passeio, mes + 1));
            persistirReserva(em, mel, acomodacoes.get(0), entrada.plusDays(1), entrada.plusDays(3), StatusReserva.FINALIZADA,
                    new ItemReserva(banho, 1));
        }

        persistirReserva(em, thor, acomodacoes.get(5), hoje.minusDays(2), hoje.plusDays(3), StatusReserva.EM_ANDAMENTO,
                new ItemReserva(banho, 1), new ItemReserva(passeio, 4));
        persistirReserva(em, bob, acomodacoes.get(2), hoje.minusDays(4), hoje, StatusReserva.EM_ANDAMENTO,
                new ItemReserva(adestramento, 2));
        persistirReserva(em, pipoca, acomodacoes.get(1), hoje, hoje.plusDays(4), StatusReserva.RESERVADA,
                new ItemReserva(banho, 1));
        persistirReserva(em, rex, acomodacoes.get(4), hoje.plusDays(7), hoje.plusDays(12), StatusReserva.RESERVADA);
        persistirReserva(em, mel, acomodacoes.get(0), hoje.plusDays(15), hoje.plusDays(18), StatusReserva.CANCELADA);
    }

    private void persistirReserva(EntityManager em, Pet pet, Acomodacao acomodacao, LocalDate entrada, LocalDate saida,
                                  StatusReserva status, ItemReserva... itens) {
        Reserva reserva = new Reserva();
        reserva.setPet(pet);
        reserva.setAcomodacao(acomodacao);
        reserva.setDataEntrada(entrada);
        reserva.setDataSaida(saida);
        reserva.setValorDiaria(acomodacao.getValorDiaria());
        reserva.setStatus(status);
        reserva.setDataCriacao(entrada.minusDays(7).atTime(10, 0));
        if (status == StatusReserva.EM_ANDAMENTO || status == StatusReserva.FINALIZADA) {
            reserva.setDataCheckIn(entrada.atTime(9, 0));
        }
        if (status == StatusReserva.FINALIZADA) {
            reserva.setDataCheckOut(saida.atTime(17, 0));
        }
        for (ItemReserva item : itens) {
            reserva.adicionarItem(item);
        }
        em.persist(reserva);
    }

    private void criarAgendamentos(EntityManager em, List<Pet> pets, List<Servico> servicos) {
        LocalDate hoje = LocalDate.now();
        persistirAgendamento(em, pets.get(3), servicos.get(0), hoje.atTime(9, 0), StatusAgendamento.CONCLUIDO);
        persistirAgendamento(em, pets.get(1), servicos.get(1), hoje.atTime(10, 30), StatusAgendamento.CONCLUIDO);
        persistirAgendamento(em, pets.get(4), servicos.get(2), hoje.atTime(14, 0), StatusAgendamento.AGENDADO);
        persistirAgendamento(em, pets.get(2), servicos.get(6), hoje.atTime(16, 0), StatusAgendamento.AGENDADO);
        persistirAgendamento(em, pets.get(0), servicos.get(3), hoje.plusDays(1).atTime(LocalTime.of(11, 0)), StatusAgendamento.AGENDADO);
        for (int mes = 1; mes <= 5; mes++) {
            persistirAgendamento(em, pets.get(mes % pets.size()), servicos.get(1),
                    hoje.minusMonths(mes).withDayOfMonth(12).atTime(15, 0), StatusAgendamento.CONCLUIDO);
        }
    }

    private void persistirAgendamento(EntityManager em, Pet pet, Servico servico, LocalDateTime dataHora, StatusAgendamento status) {
        Agendamento agendamento = new Agendamento(pet, servico, dataHora);
        agendamento.setStatus(status);
        em.persist(agendamento);
    }

    private static BigDecimal valor(String valor) {
        return new BigDecimal(valor);
    }
}
