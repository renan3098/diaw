package br.com.pucminas.matriculas.service;

import br.com.pucminas.matriculas.exception.RegraNegocioException;
import br.com.pucminas.matriculas.model.Disciplina;
import br.com.pucminas.matriculas.model.PeriodoMatricula;
import br.com.pucminas.matriculas.repository.DisciplinaRepository;
import br.com.pucminas.matriculas.repository.MatriculaRepository;
import br.com.pucminas.matriculas.repository.PeriodoMatriculaRepository;
import org.springframework.stereotype.Service;

/** A secretaria abre e encerra o período de matrículas do semestre. */
@Service
public class PeriodoService {

    private final PeriodoMatriculaRepository periodos;
    private final DisciplinaRepository disciplinas;
    private final MatriculaRepository matriculas;
    private final CobrancaService cobrancaService;

    public PeriodoService(PeriodoMatriculaRepository periodos, DisciplinaRepository disciplinas,
                          MatriculaRepository matriculas, CobrancaService cobrancaService) {
        this.periodos = periodos;
        this.disciplinas = disciplinas;
        this.matriculas = matriculas;
        this.cobrancaService = cobrancaService;
    }

    public PeriodoMatricula atual() {
        return periodos.findById(PeriodoMatricula.ID).orElseGet(() -> {
            PeriodoMatricula p = new PeriodoMatricula();
            p.setSemestre("2027/1");
            return periodos.save(p);
        });
    }

    /** Abre as matrículas de um semestre: todas as disciplinas voltam a aceitar inscrições. */
    public PeriodoMatricula abrir(String semestre) {
        PeriodoMatricula p = atual();
        p.setSemestre(semestre);
        p.setAberto(true);
        for (Disciplina d : disciplinas.findAll()) {
            d.reabrir();
            disciplinas.save(d);
        }
        return periodos.save(p);
    }

    /**
     * Encerra as matrículas: disciplinas com pelo menos 3 alunos ficam ATIVAS, as demais são CANCELADAS.
     * Depois, o sistema de cobranças é notificado com os valores finais de cada aluno.
     */
    public PeriodoMatricula encerrar() {
        PeriodoMatricula p = atual();
        if (!p.isAberto()) {
            throw RegraNegocioException.invalido("O período de matrículas já está encerrado.");
        }
        for (Disciplina d : disciplinas.findAll()) {
            d.encerrarPeriodo(matriculas.countByDisciplinaIdAndSemestre(d.getId(), p.getSemestre()));
            disciplinas.save(d);
        }
        p.setAberto(false);
        periodos.save(p);
        cobrancaService.notificarTodos(p.getSemestre());
        return p;
    }

    public PeriodoMatricula exigirAberto() {
        PeriodoMatricula p = atual();
        if (!p.isAberto()) {
            throw RegraNegocioException.invalido("O período de matrículas está fechado.");
        }
        return p;
    }
}
