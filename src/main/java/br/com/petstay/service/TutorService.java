package br.com.petstay.service;

import br.com.petstay.model.Tutor;
import br.com.petstay.repository.AgendamentoRepository;
import br.com.petstay.repository.ReservaRepository;
import br.com.petstay.repository.TutorRepository;

public class TutorService extends CrudService<Tutor> {

    private final TutorRepository tutorRepository;
    private final ReservaRepository reservaRepository = new ReservaRepository();
    private final AgendamentoRepository agendamentoRepository = new AgendamentoRepository();

    public TutorService() {
        this(new TutorRepository());
    }

    private TutorService(TutorRepository repositorio) {
        super(repositorio);
        this.tutorRepository = repositorio;
    }

    @Override
    protected void validar(Tutor tutor) {
        tutor.setNome(aparar(tutor.getNome()));
        tutor.setEmail(aparar(tutor.getEmail()));
        tutor.setEndereco(aparar(tutor.getEndereco()));

        new Validador()
                .obrigatorio(tutor.getNome(), "Nome")
                .tamanhoEntre(tutor.getNome(), 3, 120, "Nome")
                .obrigatorio(tutor.getCpf(), "CPF")
                .cpf(tutor.getCpf())
                .obrigatorio(tutor.getTelefone(), "Telefone")
                .telefone(tutor.getTelefone())
                .email(tutor.getEmail())
                .validar();

        if (tutorRepository.existeCpf(tutor.getCpf(), tutor.getId())) {
            throw new ValidacaoException("Já existe um tutor cadastrado com o CPF " + tutor.getCpf() + ".");
        }
    }

    @Override
    protected void validarExclusao(Tutor tutor) {
        long reservas = reservaRepository.contarPorTutor(tutor.getId());
        long agendamentos = agendamentoRepository.contarPorTutor(tutor.getId());
        if (reservas + agendamentos > 0) {
            throw new NegocioException("O tutor não pode ser excluído porque seus pets possuem "
                    + reservas + " reserva(s) e " + agendamentos + " agendamento(s) no histórico.");
        }
    }
}
