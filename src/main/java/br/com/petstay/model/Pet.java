package br.com.petstay.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.Period;

@Entity
@Table(name = "pet")
public class Pet implements Identificavel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Especie especie;

    @Column(length = 80)
    private String raca;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Porte porte;

    @Column(name = "data_nascimento")
    private LocalDate dataNascimento;

    private Double peso;

    @Column(length = 500)
    private String observacoes;

    @ManyToOne(optional = false)
    @JoinColumn(name = "tutor_id", nullable = false)
    private Tutor tutor;

    public Pet() {
    }

    public Pet(String nome, Especie especie, String raca, Porte porte, LocalDate dataNascimento, Double peso, Tutor tutor) {
        this.nome = nome;
        this.especie = especie;
        this.raca = raca;
        this.porte = porte;
        this.dataNascimento = dataNascimento;
        this.peso = peso;
        this.tutor = tutor;
    }

    public boolean isCao() {
        return especie == Especie.CAO;
    }

    /** Idade por extenso, ex.: "3 anos", "5 meses". */
    public String getIdadeDescricao() {
        if (dataNascimento == null) {
            return "-";
        }
        Period idade = Period.between(dataNascimento, LocalDate.now());
        if (idade.getYears() > 0) {
            return idade.getYears() + (idade.getYears() == 1 ? " ano" : " anos");
        }
        return idade.getMonths() + (idade.getMonths() == 1 ? " mês" : " meses");
    }

    @Override
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public Especie getEspecie() {
        return especie;
    }

    public void setEspecie(Especie especie) {
        this.especie = especie;
    }

    public String getRaca() {
        return raca;
    }

    public void setRaca(String raca) {
        this.raca = raca;
    }

    public Porte getPorte() {
        return porte;
    }

    public void setPorte(Porte porte) {
        this.porte = porte;
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(LocalDate dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    public Double getPeso() {
        return peso;
    }

    public void setPeso(Double peso) {
        this.peso = peso;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public Tutor getTutor() {
        return tutor;
    }

    public void setTutor(Tutor tutor) {
        this.tutor = tutor;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Pet outro)) return false;
        return id != null && id.equals(outro.id);
    }

    @Override
    public int hashCode() {
        return Pet.class.hashCode();
    }

    @Override
    public String toString() {
        return tutor == null ? nome : nome + " (" + tutor.getNome() + ")";
    }
}
