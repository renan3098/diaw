package br.com.pucminas.matriculas;

import br.com.pucminas.matriculas.config.UsuarioAutenticado;
import br.com.pucminas.matriculas.dto.Dtos.MatriculaRequest;
import br.com.pucminas.matriculas.model.*;
import br.com.pucminas.matriculas.repository.DisciplinaRepository;
import br.com.pucminas.matriculas.repository.MatriculaRepository;
import br.com.pucminas.matriculas.service.CobrancaService;
import br.com.pucminas.matriculas.service.MatriculaService;
import br.com.pucminas.matriculas.service.PeriodoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Regras de matrícula, testadas sem banco de dados. */
class RegrasMatriculaTest {

    private final UsuarioAutenticado aluno = new UsuarioAutenticado("a1", "aluno", "x", "João", Perfil.ALUNO);

    private MatriculaRepository matriculas;
    private DisciplinaRepository disciplinas;
    private PeriodoService periodoService;
    private CobrancaService cobrancaService;
    private MatriculaService service;
    private PeriodoMatricula periodo;

    @BeforeEach
    void preparar() {
        matriculas = mock(MatriculaRepository.class);
        disciplinas = mock(DisciplinaRepository.class);
        periodoService = mock(PeriodoService.class);
        cobrancaService = mock(CobrancaService.class);
        service = new MatriculaService(matriculas, disciplinas, periodoService, cobrancaService);

        periodo = new PeriodoMatricula();
        periodo.setSemestre("2027/1");
        periodo.setAberto(true);
        when(periodoService.exigirAberto()).thenReturn(periodo);

        Disciplina algoritmos = new Disciplina();
        algoritmos.setNome("Algoritmos");
        when(disciplinas.findById("d1")).thenReturn(Optional.of(algoritmos));
        when(matriculas.save(any())).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void disciplinaFicaAtivaComPeloMenos3AlunosECanceladaComMenos() {
        Disciplina d = new Disciplina();
        d.encerrarPeriodo(3);
        assertEquals(StatusDisciplina.ATIVA, d.getStatus());

        d.reabrir();
        d.encerrarPeriodo(2);
        assertEquals(StatusDisciplina.CANCELADA, d.getStatus());
    }

    @Test
    void disciplinaEncerraInscricoesAoAtingir60Alunos() {
        Disciplina d = new Disciplina();
        assertTrue(d.aceitaMatricula(59));
        assertFalse(d.aceitaMatricula(60));
    }

    @Test
    void matriculaValidaNotificaSistemaDeCobrancas() {
        Matricula m = service.matricular(new MatriculaRequest("d1", TipoMatricula.OBRIGATORIA), aluno);

        assertEquals("Algoritmos", m.getDisciplinaNome());
        verify(cobrancaService).notificar("a1", "João", "2027/1");
    }

    @Test
    void naoPermiteMaisDe4ObrigatoriasNemMaisDe2Optativas() {
        when(matriculas.countByAlunoIdAndSemestreAndTipo("a1", "2027/1", TipoMatricula.OBRIGATORIA)).thenReturn(4L);
        when(matriculas.countByAlunoIdAndSemestreAndTipo("a1", "2027/1", TipoMatricula.OPTATIVA)).thenReturn(2L);

        assertThrows(ResponseStatusException.class,
                () -> service.matricular(new MatriculaRequest("d1", TipoMatricula.OBRIGATORIA), aluno));
        assertThrows(ResponseStatusException.class,
                () -> service.matricular(new MatriculaRequest("d1", TipoMatricula.OPTATIVA), aluno));
        verify(matriculas, never()).save(any());
    }

    @Test
    void naoPermiteMatriculaEmDisciplinaLotada() {
        when(matriculas.countByDisciplinaIdAndSemestre(any(), any())).thenReturn(60L);

        assertThrows(ResponseStatusException.class,
                () -> service.matricular(new MatriculaRequest("d1", TipoMatricula.OBRIGATORIA), aluno));
    }

    @Test
    void naoPermiteMatriculaComPeriodoFechado() {
        when(periodoService.exigirAberto()).thenThrow(new ResponseStatusException(
                org.springframework.http.HttpStatus.BAD_REQUEST, "O período de matrículas está fechado."));

        assertThrows(ResponseStatusException.class,
                () -> service.matricular(new MatriculaRequest("d1", TipoMatricula.OBRIGATORIA), aluno));
    }
}
