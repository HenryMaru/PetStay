package br.com.petstay.service;

import br.com.petstay.model.Servico;
import br.com.petstay.repository.AgendamentoRepository;
import br.com.petstay.repository.ReservaRepository;
import br.com.petstay.repository.ServicoRepository;

import java.util.Comparator;
import java.util.List;

public class ServicoService extends CrudService<Servico> {

    private final ServicoRepository servicoRepository;
    private final ReservaRepository reservaRepository = new ReservaRepository();
    private final AgendamentoRepository agendamentoRepository = new AgendamentoRepository();

    public ServicoService() {
        this(new ServicoRepository());
    }

    private ServicoService(ServicoRepository repositorio) {
        super(repositorio);
        this.servicoRepository = repositorio;
    }

    public List<Servico> listarAtivos() {
        return listarTodos().stream()
                .filter(Servico::isAtivo)
                .sorted(Comparator.comparing(Servico::getNome))
                .toList();
    }

    @Override
    protected void validar(Servico servico) {
        servico.setNome(aparar(servico.getNome()));
        servico.setDescricao(aparar(servico.getDescricao()));

        new Validador()
                .obrigatorio(servico.getNome(), "Nome")
                .tamanhoEntre(servico.getNome(), 3, 80, "Nome")
                .obrigatorio(servico.getPreco(), "Preço")
                .positivo(servico.getPreco(), "Preço")
                .obrigatorio(servico.getDuracaoMinutos(), "Duração")
                .positivo(servico.getDuracaoMinutos(), "Duração")
                .validar();

        if (servicoRepository.existeNome(servico.getNome(), servico.getId())) {
            throw new ValidacaoException("Já existe um serviço chamado \"" + servico.getNome() + "\".");
        }
    }

    @Override
    protected void validarExclusao(Servico servico) {
        long usos = reservaRepository.contarItensComServico(servico.getId())
                + agendamentoRepository.contarPorServico(servico.getId());
        if (usos > 0) {
            throw new NegocioException("O serviço já foi utilizado " + usos
                    + " vez(es). Em vez de excluí-lo, desmarque a opção \"Ativo\".");
        }
    }
}
