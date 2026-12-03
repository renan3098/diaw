package br.com.pucminas.matriculas.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Registro do que foi enviado ao sistema de cobranças para um aluno no semestre. */
@Document("cobrancas")
public class Cobranca {

    @Id
    private String id;
    private String semestre;
    private String alunoId;
    private String alunoNome;
    private int quantidadeDisciplinas;
    private BigDecimal valorTotal;
    private LocalDateTime notificadoEm;

    public String getId() { return id; }
    public String getSemestre() { return semestre; }
    public void setSemestre(String semestre) { this.semestre = semestre; }
    public String getAlunoId() { return alunoId; }
    public void setAlunoId(String alunoId) { this.alunoId = alunoId; }
    public String getAlunoNome() { return alunoNome; }
    public void setAlunoNome(String alunoNome) { this.alunoNome = alunoNome; }
    public int getQuantidadeDisciplinas() { return quantidadeDisciplinas; }
    public void setQuantidadeDisciplinas(int quantidadeDisciplinas) { this.quantidadeDisciplinas = quantidadeDisciplinas; }
    public BigDecimal getValorTotal() { return valorTotal; }
    public void setValorTotal(BigDecimal valorTotal) { this.valorTotal = valorTotal; }
    public LocalDateTime getNotificadoEm() { return notificadoEm; }
    public void setNotificadoEm(LocalDateTime notificadoEm) { this.notificadoEm = notificadoEm; }
}
