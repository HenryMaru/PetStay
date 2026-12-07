package br.com.petstay.repository;

import br.com.petstay.model.Servico;

public class ServicoRepository extends RepositorioBase<Servico> {

    public ServicoRepository() {
        super(Servico.class);
    }

    @Override
    protected String consultaListagem() {
        return "select s from Servico s order by s.nome";
    }

    public boolean existeNome(String nome, Long idIgnorado) {
        return existeOutroComValor("nome", nome, idIgnorado);
    }
}
