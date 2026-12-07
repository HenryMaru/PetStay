package br.com.petstay.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Reserva de hospedagem no hotel (fluxo principal do sistema). Relaciona um
 * pet a uma acomodação durante um período e pode incluir serviços adicionais.
 */
@Entity
@Table(name = "reserva")
public class Reserva implements Identificavel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "pet_id", nullable = false)
    private Pet pet;

    @ManyToOne(optional = false)
    @JoinColumn(name = "acomodacao_id", nullable = false)
    private Acomodacao acomodacao;

    @Column(name = "data_entrada", nullable = false)
    private LocalDate dataEntrada;

    @Column(name = "data_saida", nullable = false)
    private LocalDate dataSaida;

    /** Valor da diária no momento da reserva (não muda se a acomodação for reajustada). */
    @Column(name = "valor_diaria", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorDiaria;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private StatusReserva status = StatusReserva.RESERVADA;

    @Column(length = 500)
    private String observacoes;

    @Column(name = "data_criacao", nullable = false)
    private LocalDateTime dataCriacao = LocalDateTime.now();

    @Column(name = "data_check_in")
    private LocalDateTime dataCheckIn;

    @Column(name = "data_check_out")
    private LocalDateTime dataCheckOut;

    @OneToMany(mappedBy = "reserva", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemReserva> itens = new ArrayList<>();

    public Reserva() {
    }

    /** Quantidade de diárias: o dia de saída não é cobrado (mínimo de 1 diária). */
    public long getQuantidadeDiarias() {
        return calcularDiarias(dataEntrada, dataSaida);
    }

    public static long calcularDiarias(LocalDate entrada, LocalDate saida) {
        if (entrada == null || saida == null || !saida.isAfter(entrada)) {
            return 0;
        }
        return ChronoUnit.DAYS.between(entrada, saida);
    }

    public BigDecimal getValorHospedagem() {
        if (valorDiaria == null) {
            return BigDecimal.ZERO;
        }
        return valorDiaria.multiply(BigDecimal.valueOf(getQuantidadeDiarias()));
    }

    public BigDecimal getValorServicos() {
        return itens.stream()
                .map(ItemReserva::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getValorTotal() {
        return getValorHospedagem().add(getValorServicos());
    }

    /** Verifica se o período desta reserva se sobrepõe ao período informado. */
    public boolean sobrepoe(LocalDate entrada, LocalDate saida) {
        return dataEntrada.isBefore(saida) && entrada.isBefore(dataSaida);
    }

    public void adicionarItem(ItemReserva item) {
        item.setReserva(this);
        itens.add(item);
    }

    @Override
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Pet getPet() {
        return pet;
    }

    public void setPet(Pet pet) {
        this.pet = pet;
    }

    public Acomodacao getAcomodacao() {
        return acomodacao;
    }

    public void setAcomodacao(Acomodacao acomodacao) {
        this.acomodacao = acomodacao;
    }

    public LocalDate getDataEntrada() {
        return dataEntrada;
    }

    public void setDataEntrada(LocalDate dataEntrada) {
        this.dataEntrada = dataEntrada;
    }

    public LocalDate getDataSaida() {
        return dataSaida;
    }

    public void setDataSaida(LocalDate dataSaida) {
        this.dataSaida = dataSaida;
    }

    public BigDecimal getValorDiaria() {
        return valorDiaria;
    }

    public void setValorDiaria(BigDecimal valorDiaria) {
        this.valorDiaria = valorDiaria;
    }

    public StatusReserva getStatus() {
        return status;
    }

    public void setStatus(StatusReserva status) {
        this.status = status;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(LocalDateTime dataCriacao) {
        this.dataCriacao = dataCriacao;
    }

    public LocalDateTime getDataCheckIn() {
        return dataCheckIn;
    }

    public void setDataCheckIn(LocalDateTime dataCheckIn) {
        this.dataCheckIn = dataCheckIn;
    }

    public LocalDateTime getDataCheckOut() {
        return dataCheckOut;
    }

    public void setDataCheckOut(LocalDateTime dataCheckOut) {
        this.dataCheckOut = dataCheckOut;
    }

    public List<ItemReserva> getItens() {
        return Collections.unmodifiableList(itens);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Reserva outra)) return false;
        return id != null && id.equals(outra.id);
    }

    @Override
    public int hashCode() {
        return Reserva.class.hashCode();
    }

    @Override
    public String toString() {
        return "Reserva #" + id + " - " + (pet != null ? pet.getNome() : "");
    }
}
