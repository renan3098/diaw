package br.com.pucminas.aluguelcarros.controller;

import br.com.pucminas.aluguelcarros.config.UsuarioAutenticado;
import br.com.pucminas.aluguelcarros.dto.Dtos.AutomovelRequest;
import br.com.pucminas.aluguelcarros.model.Automovel;
import br.com.pucminas.aluguelcarros.service.AutomovelService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/automoveis")
public class AutomovelController {

    private final AutomovelService service;

    public AutomovelController(AutomovelService service) {
        this.service = service;
    }

    @GetMapping
    public List<Automovel> listar() {
        return service.listar();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Automovel cadastrar(@Valid @RequestBody AutomovelRequest req, @AuthenticationPrincipal UsuarioAutenticado quem) {
        return service.cadastrar(req, quem);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado quem) {
        service.excluir(id, quem);
    }
}
