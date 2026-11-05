package br.com.pucminas.aluguelcarros.repository;

import br.com.pucminas.aluguelcarros.model.Agente;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AgenteRepository extends JpaRepository<Agente, Long> {
}
