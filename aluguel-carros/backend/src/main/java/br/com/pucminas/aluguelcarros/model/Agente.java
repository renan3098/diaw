package br.com.pucminas.aluguelcarros.model;

import jakarta.persistence.*;

/** Agente (empresa ou banco): avalia pedidos. */
@Entity
@Table(name = "agentes")
public class Agente extends Usuario {

    @Column(nullable = false, unique = true)
    private String cnpj;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoAgente tipo;

    @Override
    public Perfil getPerfil() { return Perfil.AGENTE; }

    public boolean isBanco() { return tipo == TipoAgente.BANCO; }

    public String getCnpj() { return cnpj; }
    public void setCnpj(String cnpj) { this.cnpj = cnpj; }
    public TipoAgente getTipo() { return tipo; }
    public void setTipo(TipoAgente tipo) { this.tipo = tipo; }
}
