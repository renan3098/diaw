package br.com.pucminas.matriculas.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;

/** Usuário do sistema. Todos têm login e senha. */
public abstract class Usuario {

    @Id
    private String id;

    @Indexed(unique = true)
    private String login;

    @JsonIgnore
    private String senha;

    private String nome;

    public abstract Perfil getPerfil();

    public String getId() { return id; }
    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }
    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
}
