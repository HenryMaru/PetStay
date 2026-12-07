package br.com.petstay.service;

import br.com.petstay.model.Pet;
import br.com.petstay.repository.AgendamentoRepository;
import br.com.petstay.repository.PetRepository;
import br.com.petstay.repository.ReservaRepository;

import java.time.LocalDate;
import java.util.List;

public class PetService extends CrudService<Pet> {

    private static final double PESO_MAXIMO_KG = 120;

    private final PetRepository petRepository;
    private final ReservaRepository reservaRepository = new ReservaRepository();
    private final AgendamentoRepository agendamentoRepository = new AgendamentoRepository();

    public PetService() {
        this(new PetRepository());
    }

    private PetService(PetRepository repositorio) {
        super(repositorio);
        this.petRepository = repositorio;
    }

    public List<Pet> listarPorTutor(Long tutorId) {
        return petRepository.listarPorTutor(tutorId);
    }

    /** O hotel recebe somente cães. */
    public List<Pet> listarCaes() {
        return listarTodos().stream()
                .filter(Pet::isCao)
                .toList();
    }

    @Override
    protected void validar(Pet pet) {
        pet.setNome(aparar(pet.getNome()));
        pet.setRaca(aparar(pet.getRaca()));
        pet.setObservacoes(aparar(pet.getObservacoes()));

        new Validador()
                .obrigatorio(pet.getNome(), "Nome")
                .tamanhoEntre(pet.getNome(), 2, 80, "Nome")
                .obrigatorio(pet.getTutor(), "Tutor")
                .obrigatorio(pet.getEspecie(), "Espécie")
                .obrigatorio(pet.getPorte(), "Porte")
                .positivo(pet.getPeso(), "Peso")
                .se(pet.getPeso() != null && pet.getPeso() > PESO_MAXIMO_KG,
                        "O peso informado é maior que o permitido (" + (int) PESO_MAXIMO_KG + " kg).")
                .se(pet.getDataNascimento() != null && pet.getDataNascimento().isAfter(LocalDate.now()),
                        "A data de nascimento não pode estar no futuro.")
                .validar();
    }

    @Override
    protected void validarExclusao(Pet pet) {
        long historico = reservaRepository.contarPorPet(pet.getId()) + agendamentoRepository.contarPorPet(pet.getId());
        if (historico > 0) {
            throw new NegocioException("O pet " + pet.getNome() + " possui " + historico
                    + " reserva(s)/agendamento(s) registrados e não pode ser excluído.");
        }
    }
}
