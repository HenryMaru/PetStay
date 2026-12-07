package br.com.petstay.repository;

import br.com.petstay.model.Pet;
import br.com.petstay.persistencia.JPAUtil;

import java.util.List;

public class PetRepository extends RepositorioBase<Pet> {

    public PetRepository() {
        super(Pet.class);
    }

    @Override
    protected String consultaListagem() {
        return "select p from Pet p join fetch p.tutor order by p.nome";
    }

    public List<Pet> listarPorTutor(Long tutorId) {
        return JPAUtil.executarConsulta(em -> em
                .createQuery("select p from Pet p join fetch p.tutor t where t.id = :tutor order by p.nome", Pet.class)
                .setParameter("tutor", tutorId)
                .getResultList());
    }
}
