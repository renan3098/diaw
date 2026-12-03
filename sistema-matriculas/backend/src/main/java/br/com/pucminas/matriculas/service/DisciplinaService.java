package br.com.pucminas.matriculas.service;

import br.com.pucminas.matriculas.config.UsuarioAutenticado;
import br.com.pucminas.matriculas.dto.Dtos.DisciplinaRequest;
import br.com.pucminas.matriculas.dto.Dtos.DisciplinaResponse;
import br.com.pucminas.matriculas.exception.RegraNegocioException;
import br.com.pucminas.matriculas.model.*;
import br.com.pucminas.matriculas.repository.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DisciplinaService {

    private final DisciplinaRepository disciplinas;
    private final MatriculaRepository matriculas;
    private final CursoRepository cursos;
    private final ProfessorRepository professores;
    private final PeriodoService periodoService;

    public DisciplinaService(DisciplinaRepository disciplinas, MatriculaRepository matriculas, CursoRepository cursos,
                             ProfessorRepository professores, PeriodoService periodoService) {
        this.disciplinas = disciplinas;
        this.matriculas = matriculas;
        this.cursos = cursos;
        this.professores = professores;
        this.periodoService = periodoService;
    }

    /** Todas as disciplinas, com o número de inscritos no semestre atual. */
    public List<DisciplinaResponse> listar() {
        String semestre = periodoService.atual().getSemestre();
        return disciplinas.findAll().stream()
                .map(d -> DisciplinaResponse.de(d, matriculas.countByDisciplinaIdAndSemestre(d.getId(), semestre)))
                .toList();
    }

    /** Alunos matriculados na disciplina. Professores só veem as próprias disciplinas. */
    public List<Matricula> alunos(String disciplinaId, UsuarioAutenticado quem) {
        Disciplina d = buscar(disciplinaId);
        if (quem.perfil() == Perfil.PROFESSOR && !quem.id().equals(d.getProfessorId())) {
            throw RegraNegocioException.semPermissao();
        }
        return matriculas.findByDisciplinaIdAndSemestreOrderByAlunoNome(disciplinaId, periodoService.atual().getSemestre());
    }

    public Disciplina criar(DisciplinaRequest req) {
        Curso curso = cursos.findById(req.cursoId()).orElseThrow(() -> RegraNegocioException.naoEncontrado("Curso"));
        Professor professor = professores.findById(req.professorId())
                .orElseThrow(() -> RegraNegocioException.naoEncontrado("Professor"));
        Disciplina d = new Disciplina();
        d.setNome(req.nome());
        d.setValor(req.valor());
        d.setCursoId(curso.getId());
        d.setCursoNome(curso.getNome());
        d.setProfessorId(professor.getId());
        d.setProfessorNome(professor.getNome());
        return disciplinas.save(d);
    }

    public void excluir(String id) {
        if (matriculas.existsByDisciplinaId(id)) {
            throw RegraNegocioException.invalido("Não é possível excluir: a disciplina tem alunos matriculados.");
        }
        disciplinas.delete(buscar(id));
    }

    private Disciplina buscar(String id) {
        return disciplinas.findById(id).orElseThrow(() -> RegraNegocioException.naoEncontrado("Disciplina"));
    }
}
