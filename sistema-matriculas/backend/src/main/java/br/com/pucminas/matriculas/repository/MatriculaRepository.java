package br.com.pucminas.matriculas.repository;

import br.com.pucminas.matriculas.model.Matricula;
import br.com.pucminas.matriculas.model.TipoMatricula;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface MatriculaRepository extends MongoRepository<Matricula, String> {

    List<Matricula> findByAlunoIdAndSemestre(String alunoId, String semestre);

    List<Matricula> findByDisciplinaIdAndSemestreOrderByAlunoNome(String disciplinaId, String semestre);

    long countByDisciplinaIdAndSemestre(String disciplinaId, String semestre);

    long countByAlunoIdAndSemestreAndTipo(String alunoId, String semestre, TipoMatricula tipo);

    boolean existsByAlunoIdAndDisciplinaIdAndSemestre(String alunoId, String disciplinaId, String semestre);

    boolean existsByDisciplinaId(String disciplinaId);

    boolean existsByAlunoId(String alunoId);
}
