package br.com.pucminas.matriculas.model;

import org.springframework.data.mongodb.core.mapping.Document;

@Document("alunos")
public class Aluno extends Usuario {

    private String cursoId;
    private String cursoNome;

    @Override
    public Perfil getPerfil() { return Perfil.ALUNO; }

    public String getCursoId() { return cursoId; }
    public void setCursoId(String cursoId) { this.cursoId = cursoId; }
    public String getCursoNome() { return cursoNome; }
    public void setCursoNome(String cursoNome) { this.cursoNome = cursoNome; }
}
