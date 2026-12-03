package br.com.pucminas.matriculas.controller;

import br.com.pucminas.matriculas.dto.Dtos.CursoRequest;
import br.com.pucminas.matriculas.dto.Dtos.PeriodoRequest;
import br.com.pucminas.matriculas.dto.Dtos.UsuarioRequest;
import br.com.pucminas.matriculas.model.*;
import br.com.pucminas.matriculas.repository.AlunoRepository;
import br.com.pucminas.matriculas.repository.CursoRepository;
import br.com.pucminas.matriculas.repository.ProfessorRepository;
import br.com.pucminas.matriculas.service.CadastroService;
import br.com.pucminas.matriculas.service.CobrancaService;
import br.com.pucminas.matriculas.service.PeriodoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Funções da secretaria: cursos, alunos, professores, período de matrículas e cobranças.
 * (GET /api/cursos e GET /api/periodo também são liberados para os demais usuários logados.)
 */
@RestController
@RequestMapping("/api")
public class SecretariaController {

    private final CadastroService cadastro;
    private final PeriodoService periodoService;
    private final CobrancaService cobrancaService;
    private final CursoRepository cursos;
    private final AlunoRepository alunos;
    private final ProfessorRepository professores;

    public SecretariaController(CadastroService cadastro, PeriodoService periodoService, CobrancaService cobrancaService,
                                CursoRepository cursos, AlunoRepository alunos, ProfessorRepository professores) {
        this.cadastro = cadastro;
        this.periodoService = periodoService;
        this.cobrancaService = cobrancaService;
        this.cursos = cursos;
        this.alunos = alunos;
        this.professores = professores;
    }

    // ---------- Cursos ----------
    @GetMapping("/cursos")
    public List<Curso> cursos() { return cursos.findAll(); }

    @PostMapping("/cursos")
    @ResponseStatus(HttpStatus.CREATED)
    public Curso criarCurso(@Valid @RequestBody CursoRequest req) { return cadastro.criarCurso(req); }

    @DeleteMapping("/cursos/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirCurso(@PathVariable String id) { cadastro.excluirCurso(id); }

    // ---------- Alunos ----------
    @GetMapping("/alunos")
    public List<Aluno> alunos() { return alunos.findAll(); }

    @PostMapping("/alunos")
    @ResponseStatus(HttpStatus.CREATED)
    public Aluno criarAluno(@Valid @RequestBody UsuarioRequest req) { return cadastro.criarAluno(req); }

    @DeleteMapping("/alunos/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirAluno(@PathVariable String id) { cadastro.excluirAluno(id); }

    // ---------- Professores ----------
    @GetMapping("/professores")
    public List<Professor> professores() { return professores.findAll(); }

    @PostMapping("/professores")
    @ResponseStatus(HttpStatus.CREATED)
    public Professor criarProfessor(@Valid @RequestBody UsuarioRequest req) { return cadastro.criarProfessor(req); }

    @DeleteMapping("/professores/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirProfessor(@PathVariable String id) { cadastro.excluirProfessor(id); }

    // ---------- Período de matrículas ----------
    @GetMapping("/periodo")
    public PeriodoMatricula periodo() { return periodoService.atual(); }

    @PostMapping("/periodo/abrir")
    public PeriodoMatricula abrir(@Valid @RequestBody PeriodoRequest req) { return periodoService.abrir(req.semestre()); }

    @PostMapping("/periodo/encerrar")
    public PeriodoMatricula encerrar() { return periodoService.encerrar(); }

    // ---------- Cobranças enviadas ----------
    @GetMapping("/cobrancas")
    public List<Cobranca> cobrancas() { return cobrancaService.listar(periodoService.atual().getSemestre()); }
}
