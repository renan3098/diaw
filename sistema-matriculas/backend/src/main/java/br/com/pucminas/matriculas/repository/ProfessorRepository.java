package br.com.pucminas.matriculas.repository;

import br.com.pucminas.matriculas.model.Professor;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface ProfessorRepository extends MongoRepository<Professor, String> {

    Optional<Professor> findByLogin(String login);
}
