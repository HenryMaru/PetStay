package br.com.petstay.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/**
 * Baia/suíte do hotel onde o cão fica hospedado.
 */
@Entity
@Table(name = "acomodacao")
public class Acomodacao implements Identificavel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String identificacao;

    @Enumerated(EnumType.STRING)
    @Column(name = "porte_maximo", nullable = false, length = 10)
    private Porte porteMaximo;

    @Column(name = "valor_diaria", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorDiaria;

    @Column(length = 300)
    private String descricao;

    @Column(nullable = false)
    private boolean ativa = true;

    public Acomodacao() {
    }

    public Acomodacao(String identificacao, Porte porteMaximo, BigDecimal valorDiaria, String descricao) {
        this.identificacao = identificacao;
        this.porteMaximo = porteMaximo;
        this.valorDiaria = valorDiaria;
        this.descricao = descricao;
    }

    public boolean comporta(Pet pet) {
        return pet != null && porteMaximo.comporta(pet.getPorte());
    }

    @Override
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getIdentificacao() {
        return identificacao;
    }

    public void setIdentificacao(String identificacao) {
        this.identificacao = identificacao;
    }

    public Porte getPorteMaximo() {
        return porteMaximo;
    }

    public void setPorteMaximo(Porte porteMaximo) {
        this.porteMaximo = porteMaximo;
    }

    public BigDecimal getValorDiaria() {
        return valorDiaria;
    }

    public void setValorDiaria(BigDecimal valorDiaria) {
        this.valorDiaria = valorDiaria;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public boolean isAtiva() {
        return ativa;
    }

    public void setAtiva(boolean ativa) {
        this.ativa = ativa;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Acomodacao outra)) return false;
        return id != null && id.equals(outra.id);
    }

    @Override
    public int hashCode() {
        return Acomodacao.class.hashCode();
    }

    @Override
    public String toString() {
        return identificacao + " (" + porteMaximo + ")";
    }
}
