package br.com.pucminas.aluguelcarros.service;

import br.com.pucminas.aluguelcarros.config.UsuarioAutenticado;
import br.com.pucminas.aluguelcarros.dto.Dtos.AutomovelRequest;
import br.com.pucminas.aluguelcarros.exception.RegraNegocioException;
import br.com.pucminas.aluguelcarros.model.Automovel;
import br.com.pucminas.aluguelcarros.repository.AutomovelRepository;
import br.com.pucminas.aluguelcarros.repository.PedidoRepository;
import br.com.pucminas.aluguelcarros.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** O automóvel fica registrado em nome de quem o cadastrou (cliente, empresa ou banco). */
@Service
@Transactional
public class AutomovelService {

    private final AutomovelRepository automoveis;
    private final UsuarioRepository usuarios;
    private final PedidoRepository pedidos;

    public AutomovelService(AutomovelRepository automoveis, UsuarioRepository usuarios, PedidoRepository pedidos) {
        this.automoveis = automoveis;
        this.usuarios = usuarios;
        this.pedidos = pedidos;
    }

    public List<Automovel> listar() {
        return automoveis.findAll();
    }

    public Automovel cadastrar(AutomovelRequest req, UsuarioAutenticado quem) {
        Automovel a = new Automovel();
        a.setMatricula(req.matricula());
        a.setAno(req.ano());
        a.setMarca(req.marca());
        a.setModelo(req.modelo());
        a.setPlaca(req.placa().toUpperCase());
        a.setProprietario(usuarios.findById(quem.id()).orElseThrow(RegraNegocioException::semPermissao));
        return automoveis.save(a);
    }

    public void excluir(Long id, UsuarioAutenticado quem) {
        Automovel a = buscar(id);
        if (!a.getProprietario().getId().equals(quem.id())) {
            throw RegraNegocioException.semPermissao();
        }
        if (pedidos.existsByAutomovelId(id)) {
            throw RegraNegocioException.invalido("Não é possível excluir: o automóvel possui pedidos.");
        }
        automoveis.delete(a);
    }

    public Automovel buscar(Long id) {
        return automoveis.findById(id).orElseThrow(() -> RegraNegocioException.naoEncontrado("Automóvel"));
    }
}
