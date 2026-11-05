package br.com.pucminas.aluguelcarros.controller;

import br.com.pucminas.aluguelcarros.config.UsuarioAutenticado;
import br.com.pucminas.aluguelcarros.dto.Dtos.ClienteRequest;
import br.com.pucminas.aluguelcarros.model.Cliente;
import br.com.pucminas.aluguelcarros.service.ClienteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/** CRUD de cliente (a criação é feita pelo cadastro em /api/auth/cadastro). */
@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    private final ClienteService service;

    public ClienteController(ClienteService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    public Cliente buscar(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado quem) {
        return service.buscar(id, quem);
    }

    @PutMapping("/{id}")
    public Cliente atualizar(@PathVariable Long id, @Valid @RequestBody ClienteRequest req,
                             @AuthenticationPrincipal UsuarioAutenticado quem) {
        return service.atualizar(id, req, quem);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado quem) {
        service.excluir(id, quem);
    }
}
