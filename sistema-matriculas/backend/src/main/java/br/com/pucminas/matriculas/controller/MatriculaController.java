package br.com.pucminas.matriculas.controller;

import br.com.pucminas.matriculas.config.UsuarioAutenticado;
import br.com.pucminas.matriculas.dto.Dtos.MatriculaRequest;
import br.com.pucminas.matriculas.model.Matricula;
import br.com.pucminas.matriculas.service.MatriculaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Matrículas do aluno logado. */
@RestController
@RequestMapping("/api/matriculas")
public class MatriculaController {

    private final MatriculaService service;

    public MatriculaController(MatriculaService service) {
        this.service = service;
    }

    @GetMapping
    public List<Matricula> minhas(@AuthenticationPrincipal UsuarioAutenticado aluno) {
        return service.minhas(aluno);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Matricula matricular(@Valid @RequestBody MatriculaRequest req, @AuthenticationPrincipal UsuarioAutenticado aluno) {
        return service.matricular(req, aluno);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelar(@PathVariable String id, @AuthenticationPrincipal UsuarioAutenticado aluno) {
        service.cancelar(id, aluno);
    }
}
