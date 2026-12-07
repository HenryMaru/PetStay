package br.com.petstay.repository;

import br.com.petstay.model.Tutor;

public class TutorRepository extends RepositorioBase<Tutor> {

    public TutorRepository() {
        super(Tutor.class);
    }

    @Override
    protected String consultaListagem() {
        return "select t from Tutor t order by t.nome";
    }

    public boolean existeCpf(String cpf, Long idIgnorado) {
        return existeOutroComValor("cpf", cpf, idIgnorado);
    }
}
