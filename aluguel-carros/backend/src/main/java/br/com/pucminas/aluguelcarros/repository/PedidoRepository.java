package br.com.pucminas.aluguelcarros.repository;

import br.com.pucminas.aluguelcarros.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    List<Pedido> findByClienteIdOrderByIdDesc(Long clienteId);

    List<Pedido> findAllByOrderByIdDesc();

    boolean existsByClienteId(Long clienteId);

    boolean existsByAutomovelId(Long automovelId);
}
