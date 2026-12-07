package br.com.petstay.repository;

import br.com.petstay.model.Acomodacao;

public class AcomodacaoRepository extends RepositorioBase<Acomodacao> {

    public AcomodacaoRepository() {
        super(Acomodacao.class);
    }

    @Override
    protected String consultaListagem() {
        return "select a from Acomodacao a order by a.identificacao";
    }

    public boolean existeIdentificacao(String identificacao, Long idIgnorado) {
        return existeOutroComValor("identificacao", identificacao, idIgnorado);
    }
}
