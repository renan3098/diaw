package br.com.pucminas.aluguelcarros.service;

import br.com.pucminas.aluguelcarros.config.UsuarioAutenticado;
import br.com.pucminas.aluguelcarros.dto.Dtos.AvaliacaoRequest;
import br.com.pucminas.aluguelcarros.dto.Dtos.PedidoRequest;
import br.com.pucminas.aluguelcarros.exception.RegraNegocioException;
import br.com.pucminas.aluguelcarros.model.Agente;
import br.com.pucminas.aluguelcarros.model.Cliente;
import br.com.pucminas.aluguelcarros.model.Pedido;
import br.com.pucminas.aluguelcarros.repository.AgenteRepository;
import br.com.pucminas.aluguelcarros.repository.ClienteRepository;
import br.com.pucminas.aluguelcarros.repository.PedidoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Clientes criam, modificam, consultam e cancelam os próprios pedidos.
 * Agentes consultam, modificam e avaliam (aprovam/reprovam) todos os pedidos.
 */
@Service
@Transactional
public class PedidoService {

    private final PedidoRepository pedidos;
    private final ClienteRepository clientes;
    private final AgenteRepository agentes;
    private final AutomovelService automovelService;

    public PedidoService(PedidoRepository pedidos, ClienteRepository clientes,
                         AgenteRepository agentes, AutomovelService automovelService) {
        this.pedidos = pedidos;
        this.clientes = clientes;
        this.agentes = agentes;
        this.automovelService = automovelService;
    }

    public List<Pedido> listar(UsuarioAutenticado quem) {
        return quem.isAgente() ? pedidos.findAllByOrderByIdDesc() : pedidos.findByClienteIdOrderByIdDesc(quem.id());
    }

    public Pedido criar(PedidoRequest req, UsuarioAutenticado quem) {
        Cliente cliente = clientes.findById(quem.id()).orElseThrow(RegraNegocioException::semPermissao);
        Pedido p = new Pedido();
        p.setCliente(cliente);
        preencher(p, req);
        return pedidos.save(p);
    }

    public Pedido modificar(Long id, PedidoRequest req, UsuarioAutenticado quem) {
        Pedido p = buscarComAcesso(id, quem);
        p.exigirPendente();
        preencher(p, req);
        return p;
    }

    public Pedido cancelar(Long id, UsuarioAutenticado quem) {
        Pedido p = buscarComAcesso(id, quem);
        if (quem.isAgente()) {
            throw RegraNegocioException.semPermissao();
        }
        p.cancelar();
        return p;
    }

    public Pedido avaliar(Long id, AvaliacaoRequest req, UsuarioAutenticado quem) {
        Agente agente = agentes.findById(quem.id()).orElseThrow(RegraNegocioException::semPermissao);
        Pedido p = buscarComAcesso(id, quem);
        p.avaliar(agente, req.aprovado(), req.parecer());
        return pedidos.saveAndFlush(p);
    }

    private void preencher(Pedido p, PedidoRequest req) {
        if (req.dataFim().isBefore(req.dataInicio())) {
            throw RegraNegocioException.invalido("A data de devolução deve ser depois da retirada.");
        }
        p.setAutomovel(automovelService.buscar(req.automovelId()));
        p.setDataInicio(req.dataInicio());
        p.setDataFim(req.dataFim());
    }

    /** Agentes acessam qualquer pedido; clientes, só os seus. */
    private Pedido buscarComAcesso(Long id, UsuarioAutenticado quem) {
        Pedido p = pedidos.findById(id).orElseThrow(() -> RegraNegocioException.naoEncontrado("Pedido"));
        if (!quem.isAgente() && !p.getCliente().getId().equals(quem.id())) {
            throw RegraNegocioException.semPermissao();
        }
        return p;
    }
}
