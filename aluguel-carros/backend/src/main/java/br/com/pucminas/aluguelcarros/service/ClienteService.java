package br.com.pucminas.aluguelcarros.service;

import br.com.pucminas.aluguelcarros.config.UsuarioAutenticado;
import br.com.pucminas.aluguelcarros.dto.Dtos.ClienteRequest;
import br.com.pucminas.aluguelcarros.exception.RegraNegocioException;
import br.com.pucminas.aluguelcarros.model.Cliente;
import br.com.pucminas.aluguelcarros.model.Rendimento;
import br.com.pucminas.aluguelcarros.repository.ClienteRepository;
import br.com.pucminas.aluguelcarros.repository.PedidoRepository;
import br.com.pucminas.aluguelcarros.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** CRUD de cliente. Cada cliente só acessa o próprio cadastro. */
@Service
@Transactional
public class ClienteService {

    private final ClienteRepository clientes;
    private final UsuarioRepository usuarios;
    private final PedidoRepository pedidos;
    private final PasswordEncoder encoder;

    public ClienteService(ClienteRepository clientes, UsuarioRepository usuarios,
                          PedidoRepository pedidos, PasswordEncoder encoder) {
        this.clientes = clientes;
        this.usuarios = usuarios;
        this.pedidos = pedidos;
        this.encoder = encoder;
    }

    public Cliente cadastrar(ClienteRequest req) {
        if (req.senha() == null || req.senha().isBlank()) {
            throw RegraNegocioException.invalido("Informe a senha.");
        }
        if (usuarios.existsByLogin(req.login())) {
            throw RegraNegocioException.invalido("Este login já está em uso.");
        }
        if (clientes.existsByCpf(req.cpf())) {
            throw RegraNegocioException.invalido("Este CPF já está cadastrado.");
        }
        Cliente c = new Cliente();
        c.setLogin(req.login());
        preencher(c, req);
        return clientes.save(c);
    }

    public Cliente buscar(Long id, UsuarioAutenticado quem) {
        if (!id.equals(quem.id())) {
            throw RegraNegocioException.semPermissao();
        }
        return clientes.findById(id).orElseThrow(() -> RegraNegocioException.naoEncontrado("Cliente"));
    }

    public Cliente atualizar(Long id, ClienteRequest req, UsuarioAutenticado quem) {
        Cliente c = buscar(id, quem);
        preencher(c, req);
        return c;
    }

    public void excluir(Long id, UsuarioAutenticado quem) {
        Cliente c = buscar(id, quem);
        if (pedidos.existsByClienteId(id)) {
            throw RegraNegocioException.invalido("Não é possível excluir: você possui pedidos registrados.");
        }
        clientes.delete(c);
    }

    private void preencher(Cliente c, ClienteRequest req) {
        if (req.senha() != null && !req.senha().isBlank()) {
            c.setSenha(encoder.encode(req.senha()));
        }
        c.setNome(req.nome());
        c.setEndereco(req.endereco());
        c.setRg(req.rg());
        c.setCpf(req.cpf());
        c.setProfissao(req.profissao());
        c.setRendimentos(req.rendimentos() == null ? List.of() : req.rendimentos().stream().map(r -> {
            Rendimento rendimento = new Rendimento();
            rendimento.setEntidadeEmpregadora(r.entidadeEmpregadora());
            rendimento.setValor(r.valor());
            return rendimento;
        }).toList());
    }
}
