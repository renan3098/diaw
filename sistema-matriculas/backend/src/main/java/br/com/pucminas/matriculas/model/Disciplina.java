package br.com.pucminas.matriculas.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;

/**
 * Disciplina oferecida no semestre.
 * Aceita no máximo 60 alunos. Ao fim do período de matrículas, fica ATIVA
 * se tiver pelo menos 3 alunos; caso contrário, é CANCELADA.
 */
@Document("disciplinas")
public class Disciplina {

    public static final int MAXIMO_ALUNOS = 60;
    public static final int MINIMO_ALUNOS = 3;

    @Id
    private String id;
    private String nome;
    private BigDecimal valor;
    private String cursoId;
    private String cursoNome;
    private String professorId;
    private String professorNome;
    private StatusDisciplina status = StatusDisciplina.ABERTA;

    /** Pode receber mais uma matrícula? */
    public boolean aceitaMatricula(long inscritos) {
        return status == StatusDisciplina.ABERTA && inscritos < MAXIMO_ALUNOS;
    }

    /** Chamado no fim do período de matrículas. */
    public void encerrarPeriodo(long inscritos) {
        status = inscritos >= MINIMO_ALUNOS ? StatusDisciplina.ATIVA : StatusDisciplina.CANCELADA;
    }

    public void reabrir() {
        status = StatusDisciplina.ABERTA;
    }

    public String getId() { return id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor; }
    public String getCursoId() { return cursoId; }
    public void setCursoId(String cursoId) { this.cursoId = cursoId; }
    public String getCursoNome() { return cursoNome; }
    public void setCursoNome(String cursoNome) { this.cursoNome = cursoNome; }
    public String getProfessorId() { return professorId; }
    public void setProfessorId(String professorId) { this.professorId = professorId; }
    public String getProfessorNome() { return professorNome; }
    public void setProfessorNome(String professorNome) { this.professorNome = professorNome; }
    public StatusDisciplina getStatus() { return status; }
}
