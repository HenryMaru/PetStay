package br.com.petstay.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/**
 * Serviço adicional contratado dentro de uma reserva (ex.: 2 banhos, 3 passeios).
 */
@Entity
@Table(name = "item_reserva")
public class ItemReserva implements Identificavel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "reserva_id", nullable = false)
    private Reserva reserva;

    @ManyToOne(optional = false)
    @JoinColumn(name = "servico_id", nullable = false)
    private Servico servico;

    @Column(nullable = false)
    private int quantidade;

    /** Preço do serviço no momento da contratação. */
    @Column(name = "valor_unitario", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorUnitario;

    public ItemReserva() {
    }

    public ItemReserva(Servico servico, int quantidade) {
        this.servico = servico;
        this.quantidade = quantidade;
        this.valorUnitario = servico.getPreco();
    }

    public BigDecimal getSubtotal() {
        return valorUnitario.multiply(BigDecimal.valueOf(quantidade));
    }

    /** Cria um item com os mesmos dados, usado ao editar reservas sem alterar o original. */
    public ItemReserva copiar() {
        ItemReserva copia = new ItemReserva();
        copia.id = id;
        copia.servico = servico;
        copia.quantidade = quantidade;
        copia.valorUnitario = valorUnitario;
        return copia;
    }

    @Override
    public Long getId() {
        return id;
    }

    public Reserva getReserva() {
        return reserva;
    }

    void setReserva(Reserva reserva) {
        this.reserva = reserva;
    }

    public Servico getServico() {
        return servico;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    public BigDecimal getValorUnitario() {
        return valorUnitario;
    }

    @Override
    public String toString() {
        return quantidade + "x " + servico.getNome();
    }
}
