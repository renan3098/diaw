package br.com.pucminas.aluguelcarros.model;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

/** Cliente: dados de identificação, profissão e até 3 rendimentos. */
@Entity
@Table(name = "clientes")
public class Cliente extends Usuario {

    public static final int MAX_RENDIMENTOS = 3;

    @Column(nullable = false)
    private String rg;

    @Column(nullable = false, unique = true)
    private String cpf;

    private String profissao;

    @OneToMany(mappedBy = "cliente", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<Rendimento> rendimentos = new ArrayList<>();

    @Override
    public Perfil getPerfil() { return Perfil.CLIENTE; }

    public void setRendimentos(List<Rendimento> novos) {
        if (novos.size() > MAX_RENDIMENTOS) {
            throw new IllegalArgumentException("O cliente pode ter no máximo 3 rendimentos.");
        }
        rendimentos.clear();
        for (Rendimento r : novos) {
            r.setCliente(this);
            rendimentos.add(r);
        }
    }

    public String getRg() { return rg; }
    public void setRg(String rg) { this.rg = rg; }
    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }
    public String getProfissao() { return profissao; }
    public void setProfissao(String profissao) { this.profissao = profissao; }
    public List<Rendimento> getRendimentos() { return rendimentos; }
}
