package br.com.pucminas.matriculas.service;

import br.com.pucminas.matriculas.config.UsuarioAutenticado;
import br.com.pucminas.matriculas.dto.Dtos.MatriculaRequest;
import br.com.pucminas.matriculas.exception.RegraNegocioException;
import br.com.pucminas.matriculas.model.Disciplina;
import br.com.pucminas.matriculas.model.Matricula;
import br.com.pucminas.matriculas.model.PeriodoMatricula;
import br.com.pucminas.matriculas.model.TipoMatricula;
import br.com.pucminas.matriculas.repository.DisciplinaRepository;
import br.com.pucminas.matriculas.repository.MatriculaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/** Matrículas do aluno: até 4 obrigatórias e 2 optativas por semestre, durante o período aberto. */
@Service
public class MatriculaService {

    private final MatriculaRepository matriculas;
    private final DisciplinaRepository disciplinas;
    private final PeriodoService periodoService;
    private final CobrancaService cobrancaService;

    public MatriculaService(MatriculaRepository matriculas, DisciplinaRepository disciplinas,
                            PeriodoService periodoService, CobrancaService cobrancaService) {
        this.matriculas = matriculas;
        this.disciplinas = disciplinas;
        this.periodoService = periodoService;
        this.cobrancaService = cobrancaService;
    }

    public List<Matricula> minhas(UsuarioAutenticado aluno) {
        return matriculas.findByAlunoIdAndSemestre(aluno.id(), periodoService.atual().getSemestre());
    }

    public Matricula matricular(MatriculaRequest req, UsuarioAutenticado aluno) {
        PeriodoMatricula periodo = periodoService.exigirAberto();
        String semestre = periodo.getSemestre();
        Disciplina d = disciplinas.findById(req.disciplinaId())
                .orElseThrow(() -> RegraNegocioException.naoEncontrado("Disciplina"));

        if (matriculas.existsByAlunoIdAndDisciplinaIdAndSemestre(aluno.id(), d.getId(), semestre)) {
            throw RegraNegocioException.invalido("Você já está matriculado em " + d.getNome() + ".");
        }
        if (!d.aceitaMatricula(matriculas.countByDisciplinaIdAndSemestre(d.getId(), semestre))) {
            throw RegraNegocioException.invalido("As inscrições para " + d.getNome() + " estão encerradas.");
        }
        long atuais = matriculas.countByAlunoIdAndSemestreAndTipo(aluno.id(), semestre, req.tipo());
        if (atuais >= Matricula.limite(req.tipo())) {
            String tipo = req.tipo() == TipoMatricula.OBRIGATORIA ? "obrigatórias" : "optativas";
            throw RegraNegocioException.invalido("Você já atingiu o limite de " + Matricula.limite(req.tipo()) + " disciplinas " + tipo + ".");
        }

        Matricula m = new Matricula();
        m.setSemestre(semestre);
        m.setAlunoId(aluno.id());
        m.setAlunoNome(aluno.nome());
        m.setDisciplinaId(d.getId());
        m.setDisciplinaNome(d.getNome());
        m.setTipo(req.tipo());
        matriculas.save(m);

        cobrancaService.notificar(aluno.id(), aluno.nome(), semestre);
        return m;
    }

    public void cancelar(String matriculaId, UsuarioAutenticado aluno) {
        periodoService.exigirAberto();
        Matricula m = matriculas.findById(matriculaId)
                .orElseThrow(() -> RegraNegocioException.naoEncontrado("Matrícula"));
        if (!m.getAlunoId().equals(aluno.id())) {
            throw RegraNegocioException.semPermissao();
        }
        matriculas.delete(m);
        cobrancaService.notificar(aluno.id(), aluno.nome(), m.getSemestre());
    }
}
