package br.com.pucminas.matriculas.dto;

import br.com.pucminas.matriculas.model.Disciplina;
import br.com.pucminas.matriculas.model.Perfil;
import br.com.pucminas.matriculas.model.StatusDisciplina;
import br.com.pucminas.matriculas.model.TipoMatricula;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/** Dados recebidos e enviados pela API. */
public final class Dtos {

    private Dtos() {}

    public record LoginRequest(@NotBlank String login, @NotBlank String senha) {}

    public record UsuarioLogado(String id, String nome, Perfil perfil) {}

    public record CursoRequest(@NotBlank String nome, @NotNull @Positive Integer creditos) {}

    public record DisciplinaRequest(@NotBlank String nome, @NotNull @Positive BigDecimal valor,
                                    @NotBlank String cursoId, @NotBlank String professorId) {}

    /** Usado para criar alunos (com cursoId) e professores (sem cursoId). */
    public record UsuarioRequest(@NotBlank String login, @NotBlank String senha, @NotBlank String nome, String cursoId) {}

    public record MatriculaRequest(@NotBlank String disciplinaId, @NotNull TipoMatricula tipo) {}

    public record PeriodoRequest(@NotBlank String semestre) {}

    /** Disciplina com a quantidade de inscritos no semestre atual. */
    public record DisciplinaResponse(String id, String nome, BigDecimal valor, String cursoNome,
                                     String professorId, String professorNome, StatusDisciplina status,
                                     long inscritos, boolean aceitaMatricula) {

        public static DisciplinaResponse de(Disciplina d, long inscritos) {
            return new DisciplinaResponse(d.getId(), d.getNome(), d.getValor(), d.getCursoNome(),
                    d.getProfessorId(), d.getProfessorNome(), d.getStatus(), inscritos, d.aceitaMatricula(inscritos));
        }
    }
}
