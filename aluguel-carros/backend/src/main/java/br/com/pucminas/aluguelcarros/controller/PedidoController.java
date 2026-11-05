package br.com.pucminas.aluguelcarros.controller;

import br.com.pucminas.aluguelcarros.config.UsuarioAutenticado;
import br.com.pucminas.aluguelcarros.dto.Dtos.AvaliacaoRequest;
import br.com.pucminas.aluguelcarros.dto.Dtos.PedidoRequest;
import br.com.pucminas.aluguelcarros.model.Pedido;
import br.com.pucminas.aluguelcarros.service.PedidoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService service;

    public PedidoController(PedidoService service) {
        this.service = service;
    }

    @GetMapping
    public List<Pedido> listar(@AuthenticationPrincipal UsuarioAutenticado quem) {
        return service.listar(quem);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Pedido criar(@Valid @RequestBody PedidoRequest req, @AuthenticationPrincipal UsuarioAutenticado quem) {
        return service.criar(req, quem);
    }

    @PutMapping("/{id}")
    public Pedido modificar(@PathVariable Long id, @Valid @RequestBody PedidoRequest req,
                            @AuthenticationPrincipal UsuarioAutenticado quem) {
        return service.modificar(id, req, quem);
    }

    @PostMapping("/{id}/cancelar")
    public Pedido cancelar(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado quem) {
        return service.cancelar(id, quem);
    }

    @PostMapping("/{id}/avaliar")
    public Pedido avaliar(@PathVariable Long id, @Valid @RequestBody AvaliacaoRequest req,
                          @AuthenticationPrincipal UsuarioAutenticado quem) {
        return service.avaliar(id, req, quem);
    }
}
