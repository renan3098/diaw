package br.com.pucminas.aluguelcarros.controller;

import br.com.pucminas.aluguelcarros.config.UsuarioAutenticado;
import br.com.pucminas.aluguelcarros.dto.Dtos.ClienteRequest;
import br.com.pucminas.aluguelcarros.dto.Dtos.LoginRequest;
import br.com.pucminas.aluguelcarros.model.Cliente;
import br.com.pucminas.aluguelcarros.model.Usuario;
import br.com.pucminas.aluguelcarros.repository.UsuarioRepository;
import br.com.pucminas.aluguelcarros.service.ClienteService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;

/** Login, usuário logado e cadastro de cliente. O logout é POST /api/auth/logout. */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository contextRepository;
    private final UsuarioRepository usuarios;
    private final ClienteService clienteService;

    public AuthController(AuthenticationManager authenticationManager, SecurityContextRepository contextRepository,
                          UsuarioRepository usuarios, ClienteService clienteService) {
        this.authenticationManager = authenticationManager;
        this.contextRepository = contextRepository;
        this.usuarios = usuarios;
        this.clienteService = clienteService;
    }

    @PostMapping("/login")
    public Usuario login(@Valid @RequestBody LoginRequest req, HttpServletRequest request, HttpServletResponse response) {
        Authentication auth = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(req.login(), req.senha()));
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        contextRepository.saveContext(context, request, response);
        return me((UsuarioAutenticado) auth.getPrincipal());
    }

    @GetMapping("/me")
    public Usuario me(@AuthenticationPrincipal UsuarioAutenticado quem) {
        return usuarios.findById(quem.id()).orElseThrow();
    }

    @PostMapping("/cadastro")
    @ResponseStatus(HttpStatus.CREATED)
    public Cliente cadastrar(@Valid @RequestBody ClienteRequest req) {
        return clienteService.cadastrar(req);
    }
}
