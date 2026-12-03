package br.com.pucminas.matriculas.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/** Matrícula de um aluno em uma disciplina, em um semestre. */
@Document("matriculas")
public class Matricula {

    public static final int MAXIMO_OBRIGATORIAS = 4;
    public static final int MAXIMO_OPTATIVAS = 2;

    @Id
    private String id;
    private String semestre;
    private String alunoId;
    private String alunoNome;
    private String disciplinaId;
    private String disciplinaNome;
    private TipoMatricula tipo;
    private LocalDateTime data = LocalDateTime.now();

    /** Limite por semestre: 4 obrigatórias (1ª opção) e 2 optativas. */
    public static int limite(TipoMatricula tipo) {
        return tipo == TipoMatricula.OBRIGATORIA ? MAXIMO_OBRIGATORIAS : MAXIMO_OPTATIVAS;
    }

    public String getId() { return id; }
    public String getSemestre() { return semestre; }
    public void setSemestre(String semestre) { this.semestre = semestre; }
    public String getAlunoId() { return alunoId; }
    public void setAlunoId(String alunoId) { this.alunoId = alunoId; }
    public String getAlunoNome() { return alunoNome; }
    public void setAlunoNome(String alunoNome) { this.alunoNome = alunoNome; }
    public String getDisciplinaId() { return disciplinaId; }
    public void setDisciplinaId(String disciplinaId) { this.disciplinaId = disciplinaId; }
    public String getDisciplinaNome() { return disciplinaNome; }
    public void setDisciplinaNome(String disciplinaNome) { this.disciplinaNome = disciplinaNome; }
    public TipoMatricula getTipo() { return tipo; }
    public void setTipo(TipoMatricula tipo) { this.tipo = tipo; }
    public LocalDateTime getData() { return data; }
}
