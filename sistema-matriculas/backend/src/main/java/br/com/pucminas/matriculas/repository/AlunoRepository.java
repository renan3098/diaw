package br.com.pucminas.matriculas.repository;

import br.com.pucminas.matriculas.model.Aluno;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface AlunoRepository extends MongoRepository<Aluno, String> {

    Optional<Aluno> findByLogin(String login);

    boolean existsByCursoId(String cursoId);
}
