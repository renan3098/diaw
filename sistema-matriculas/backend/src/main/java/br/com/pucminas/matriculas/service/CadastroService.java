package br.com.pucminas.matriculas.service;

import br.com.pucminas.matriculas.dto.Dtos.CursoRequest;
import br.com.pucminas.matriculas.dto.Dtos.UsuarioRequest;
import br.com.pucminas.matriculas.exception.RegraNegocioException;
import br.com.pucminas.matriculas.model.Aluno;
import br.com.pucminas.matriculas.model.Curso;
import br.com.pucminas.matriculas.model.Professor;
import br.com.pucminas.matriculas.model.Usuario;
import br.com.pucminas.matriculas.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/** Cadastros mantidos pela secretaria: cursos, alunos e professores. */
@Service
public class CadastroService {

    private final CursoRepository cursos;
    private final AlunoRepository alunos;
    private final ProfessorRepository professores;
    private final SecretariaRepository secretarias;
    private final DisciplinaRepository disciplinas;
    private final MatriculaRepository matriculas;
    private final PasswordEncoder encoder;

    public CadastroService(CursoRepository cursos, AlunoRepository alunos, ProfessorRepository professores,
                           SecretariaRepository secretarias, DisciplinaRepository disciplinas,
                           MatriculaRepository matriculas, PasswordEncoder encoder) {
        this.cursos = cursos;
        this.alunos = alunos;
        this.professores = professores;
        this.secretarias = secretarias;
        this.disciplinas = disciplinas;
        this.matriculas = matriculas;
        this.encoder = encoder;
    }

    public Curso criarCurso(CursoRequest req) {
        Curso c = new Curso();
        c.setNome(req.nome());
        c.setCreditos(req.creditos());
        return cursos.save(c);
    }

    public void excluirCurso(String id) {
        if (disciplinas.existsByCursoId(id) || alunos.existsByCursoId(id)) {
            throw RegraNegocioException.invalido("Não é possível excluir: o curso tem disciplinas ou alunos.");
        }
        cursos.deleteById(id);
    }

    public Aluno criarAluno(UsuarioRequest req) {
        if (req.cursoId() == null || req.cursoId().isBlank()) {
            throw RegraNegocioException.invalido("Escolha o curso do aluno.");
        }
        Curso curso = cursos.findById(req.cursoId()).orElseThrow(() -> RegraNegocioException.naoEncontrado("Curso"));
        Aluno a = preencher(new Aluno(), req);
        a.setCursoId(curso.getId());
        a.setCursoNome(curso.getNome());
        return alunos.save(a);
    }

    public void excluirAluno(String id) {
        if (matriculas.existsByAlunoId(id)) {
            throw RegraNegocioException.invalido("Não é possível excluir: o aluno tem matrículas.");
        }
        alunos.deleteById(id);
    }

    public Professor criarProfessor(UsuarioRequest req) {
        return professores.save(preencher(new Professor(), req));
    }

    public void excluirProfessor(String id) {
        if (disciplinas.existsByProfessorId(id)) {
            throw RegraNegocioException.invalido("Não é possível excluir: o professor leciona disciplinas.");
        }
        professores.deleteById(id);
    }

    /** O login é único entre alunos, professores e secretaria. */
    private <T extends Usuario> T preencher(T u, UsuarioRequest req) {
        if (alunos.findByLogin(req.login()).isPresent() || professores.findByLogin(req.login()).isPresent()
                || secretarias.findByLogin(req.login()).isPresent()) {
            throw RegraNegocioException.invalido("Este login já está em uso.");
        }
        u.setLogin(req.login());
        u.setSenha(encoder.encode(req.senha()));
        u.setNome(req.nome());
        return u;
    }
}
