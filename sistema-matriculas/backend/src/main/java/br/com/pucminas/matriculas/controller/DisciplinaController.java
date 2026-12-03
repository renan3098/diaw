package br.com.pucminas.matriculas.controller;

import br.com.pucminas.matriculas.config.UsuarioAutenticado;
import br.com.pucminas.matriculas.dto.Dtos.DisciplinaRequest;
import br.com.pucminas.matriculas.dto.Dtos.DisciplinaResponse;
import br.com.pucminas.matriculas.model.Disciplina;
import br.com.pucminas.matriculas.model.Matricula;
import br.com.pucminas.matriculas.service.DisciplinaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/disciplinas")
public class DisciplinaController {

    private final DisciplinaService service;

    public DisciplinaController(DisciplinaService service) {
        this.service = service;
    }

    @GetMapping
    public List<DisciplinaResponse> listar() {
        return service.listar();
    }

    /** Alunos matriculados (professor da disciplina ou secretaria). */
    @GetMapping("/{id}/alunos")
    public List<Matricula> alunos(@PathVariable String id, @AuthenticationPrincipal UsuarioAutenticado quem) {
        return service.alunos(id, quem);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Disciplina criar(@Valid @RequestBody DisciplinaRequest req) {
        return service.criar(req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable String id) {
        service.excluir(id);
    }
}
