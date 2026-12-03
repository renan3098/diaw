package br.com.pucminas.matriculas.repository;

import br.com.pucminas.matriculas.model.Secretaria;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface SecretariaRepository extends MongoRepository<Secretaria, String> {

    Optional<Secretaria> findByLogin(String login);
}
