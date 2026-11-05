package br.com.pucminas.aluguelcarros.model;

import jakarta.persistence.*;

import java.time.LocalDate;

/**
 * Pedido de aluguel.
 * PENDENTE -> APROVADO (gera contrato) | REPROVADO | CANCELADO
 */
@Entity
@Table(name = "pedidos")
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Cliente cliente;

    @ManyToOne(optional = false)
    private Automovel automovel;

    @Column(nullable = false)
    private LocalDate dataInicio;

    @Column(nullable = false)
    private LocalDate dataFim;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusPedido status = StatusPedido.PENDENTE;

    private String parecer;

    @OneToOne(mappedBy = "pedido", cascade = CascadeType.ALL)
    private Contrato contrato;

    /** Parecer financeiro do agente. Se aprovado, o contrato é gerado. */
    public void avaliar(Agente agente, boolean aprovado, String parecer) {
        exigirPendente();
        this.parecer = parecer;
        if (aprovado) {
            this.status = StatusPedido.APROVADO;
            this.contrato = new Contrato(this, agente);
        } else {
            this.status = StatusPedido.REPROVADO;
        }
    }

    public void cancelar() {
        exigirPendente();
        this.status = StatusPedido.CANCELADO;
    }

    public void exigirPendente() {
        if (status != StatusPedido.PENDENTE) {
            throw new IllegalStateException("Só é possível alterar pedidos pendentes.");
        }
    }

    public Long getId() { return id; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
    public Automovel getAutomovel() { return automovel; }
    public void setAutomovel(Automovel automovel) { this.automovel = automovel; }
    public LocalDate getDataInicio() { return dataInicio; }
    public void setDataInicio(LocalDate dataInicio) { this.dataInicio = dataInicio; }
    public LocalDate getDataFim() { return dataFim; }
    public void setDataFim(LocalDate dataFim) { this.dataFim = dataFim; }
    public StatusPedido getStatus() { return status; }
    public String getParecer() { return parecer; }
    public Contrato getContrato() { return contrato; }
}
