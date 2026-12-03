package br.com.pucminas.matriculas.repository;

import br.com.pucminas.matriculas.model.Disciplina;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface DisciplinaRepository extends MongoRepository<Disciplina, String> {

    List<Disciplina> findByProfessorId(String professorId);

    boolean existsByCursoId(String cursoId);

    boolean existsByProfessorId(String professorId);
}
