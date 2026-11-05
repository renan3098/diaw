package br.com.pucminas.aluguelcarros.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalDate;

/**
 * Contrato gerado quando o pedido é aprovado.
 * Se o agente que aprovou for um banco, o contrato é de crédito (banco preenchido).
 */
@Entity
@Table(name = "contratos")
public class Contrato {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @OneToOne(optional = false)
    private Pedido pedido;

    @Column(nullable = false)
    private LocalDate dataAssinatura = LocalDate.now();

    /** Banco que concedeu o crédito (null quando não há crédito). */
    @ManyToOne
    private Agente banco;

    protected Contrato() {}

    public Contrato(Pedido pedido, Agente agente) {
        this.pedido = pedido;
        this.banco = agente.isBanco() ? agente : null;
    }

    public boolean isCredito() { return banco != null; }

    public Long getId() { return id; }
    public Pedido getPedido() { return pedido; }
    public LocalDate getDataAssinatura() { return dataAssinatura; }
    public Agente getBanco() { return banco; }
}
