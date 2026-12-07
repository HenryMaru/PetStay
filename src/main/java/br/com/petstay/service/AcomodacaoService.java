package br.com.petstay.service;

import br.com.petstay.model.Acomodacao;
import br.com.petstay.repository.AcomodacaoRepository;
import br.com.petstay.repository.ReservaRepository;

import java.util.List;

public class AcomodacaoService extends CrudService<Acomodacao> {

    private final AcomodacaoRepository acomodacaoRepository;
    private final ReservaRepository reservaRepository = new ReservaRepository();

    public AcomodacaoService() {
        this(new AcomodacaoRepository());
    }

    private AcomodacaoService(AcomodacaoRepository repositorio) {
        super(repositorio);
        this.acomodacaoRepository = repositorio;
    }

    public List<Acomodacao> listarAtivas() {
        return listarTodos().stream().filter(Acomodacao::isAtiva).toList();
    }

    @Override
    protected void validar(Acomodacao acomodacao) {
        acomodacao.setIdentificacao(aparar(acomodacao.getIdentificacao()));
        acomodacao.setDescricao(aparar(acomodacao.getDescricao()));

        new Validador()
                .obrigatorio(acomodacao.getIdentificacao(), "Identificação")
                .tamanhoEntre(acomodacao.getIdentificacao(), 2, 40, "Identificação")
                .obrigatorio(acomodacao.getPorteMaximo(), "Porte máximo")
                .obrigatorio(acomodacao.getValorDiaria(), "Valor da diária")
                .positivo(acomodacao.getValorDiaria(), "Valor da diária")
                .validar();

        if (acomodacaoRepository.existeIdentificacao(acomodacao.getIdentificacao(), acomodacao.getId())) {
            throw new ValidacaoException("Já existe uma acomodação identificada como \""
                    + acomodacao.getIdentificacao() + "\".");
        }
    }

    @Override
    protected void validarExclusao(Acomodacao acomodacao) {
        long reservas = reservaRepository.contarPorAcomodacao(acomodacao.getId());
        if (reservas > 0) {
            throw new NegocioException("A acomodação possui " + reservas
                    + " reserva(s) no histórico. Desmarque a opção \"Ativa\" para deixar de utilizá-la.");
        }
    }
}
