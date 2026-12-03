package br.com.pucminas.matriculas.repository;

import br.com.pucminas.matriculas.model.PeriodoMatricula;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PeriodoMatriculaRepository extends MongoRepository<PeriodoMatricula, String> {
}
