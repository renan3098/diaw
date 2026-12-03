package br.com.pucminas.matriculas.service;

import br.com.pucminas.matriculas.model.Cobranca;
import br.com.pucminas.matriculas.model.Disciplina;
import br.com.pucminas.matriculas.model.Matricula;
import br.com.pucminas.matriculas.model.StatusDisciplina;
import br.com.pucminas.matriculas.repository.CobrancaRepository;
import br.com.pucminas.matriculas.repository.DisciplinaRepository;
import br.com.pucminas.matriculas.repository.MatriculaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Integração com o sistema de cobranças (stub).
 * O sistema real é externo; aqui a notificação é registrada na coleção "cobrancas" e no log.
 */
@Service
public class CobrancaService {

    private static final Logger log = LoggerFactory.getLogger(CobrancaService.class);

    private final CobrancaRepository cobrancas;
    private final MatriculaRepository matriculas;
    private final DisciplinaRepository disciplinas;

    public CobrancaService(CobrancaRepository cobrancas, MatriculaRepository matriculas,
                           DisciplinaRepository disciplinas) {
        this.cobrancas = cobrancas;
        this.matriculas = matriculas;
        this.disciplinas = disciplinas;
    }

    /** Notifica o sistema de cobranças com as disciplinas do aluno no semestre (as canceladas não são cobradas). */
    public void notificar(String alunoId, String alunoNome, String semestre) {
        List<Disciplina> cobradas = matriculas.findByAlunoIdAndSemestre(alunoId, semestre).stream()
                .map(m -> disciplinas.findById(m.getDisciplinaId()).orElse(null))
                .filter(d -> d != null && d.getStatus() != StatusDisciplina.CANCELADA)
                .toList();

        Cobranca c = cobrancas.findByAlunoIdAndSemestre(alunoId, semestre).orElseGet(Cobranca::new);
        c.setAlunoId(alunoId);
        c.setAlunoNome(alunoNome);
        c.setSemestre(semestre);
        c.setQuantidadeDisciplinas(cobradas.size());
        c.setValorTotal(cobradas.stream().map(Disciplina::getValor).reduce(BigDecimal.ZERO, BigDecimal::add));
        c.setNotificadoEm(LocalDateTime.now());
        cobrancas.save(c);

        log.info("Sistema de cobranças notificado: aluno={} semestre={} disciplinas={} total={}",
                alunoNome, semestre, c.getQuantidadeDisciplinas(), c.getValorTotal());
    }

    /** Usado no encerramento do período: atualiza a cobrança de todos os alunos matriculados. */
    public void notificarTodos(String semestre) {
        matriculas.findAll().stream()
                .filter(m -> semestre.equals(m.getSemestre()))
                .collect(Collectors.toMap(Matricula::getAlunoId, Matricula::getAlunoNome, (a, b) -> a))
                .forEach((alunoId, alunoNome) -> notificar(alunoId, alunoNome, semestre));
    }

    public List<Cobranca> listar(String semestre) {
        return cobrancas.findBySemestreOrderByAlunoNome(semestre);
    }
}
