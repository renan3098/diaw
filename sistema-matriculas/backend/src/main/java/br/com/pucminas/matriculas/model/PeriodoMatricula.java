package br.com.pucminas.matriculas.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/** Período de matrículas do semestre. Só com ele aberto os alunos podem se matricular ou cancelar. */
@Document("periodo")
public class PeriodoMatricula {

    public static final String ID = "atual";

    @Id
    private String id = ID;
    private String semestre;
    private boolean aberto;

    public String getId() { return id; }
    public String getSemestre() { return semestre; }
    public void setSemestre(String semestre) { this.semestre = semestre; }
    public boolean isAberto() { return aberto; }
    public void setAberto(boolean aberto) { this.aberto = aberto; }
}
