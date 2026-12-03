package br.com.pucminas.matriculas.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/** Curso: nome, créditos e as disciplinas que o compõem (Disciplina.cursoId). */
@Document("cursos")
public class Curso {

    @Id
    private String id;
    private String nome;
    private int creditos;

    public String getId() { return id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public int getCreditos() { return creditos; }
    public void setCreditos(int creditos) { this.creditos = creditos; }
}
