package br.com.pucminas.matriculas.config;

import br.com.pucminas.matriculas.dto.Dtos.CursoRequest;
import br.com.pucminas.matriculas.dto.Dtos.DisciplinaRequest;
import br.com.pucminas.matriculas.dto.Dtos.UsuarioRequest;
import br.com.pucminas.matriculas.model.Curso;
import br.com.pucminas.matriculas.model.Professor;
import br.com.pucminas.matriculas.model.Secretaria;
import br.com.pucminas.matriculas.repository.SecretariaRepository;
import br.com.pucminas.matriculas.service.CadastroService;
import br.com.pucminas.matriculas.service.DisciplinaService;
import br.com.pucminas.matriculas.service.PeriodoService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** Dados de exemplo criados na primeira execução (senha de todos: 123456). */
@Component
public class DadosIniciais implements CommandLineRunner {

    private static final String SENHA = "123456";

    private final SecretariaRepository secretarias;
    private final CadastroService cadastro;
    private final DisciplinaService disciplinas;
    private final PeriodoService periodo;
    private final PasswordEncoder encoder;

    public DadosIniciais(SecretariaRepository secretarias, CadastroService cadastro, DisciplinaService disciplinas,
                         PeriodoService periodo, PasswordEncoder encoder) {
        this.secretarias = secretarias;
        this.cadastro = cadastro;
        this.disciplinas = disciplinas;
        this.periodo = periodo;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (secretarias.count() > 0) return;

        Secretaria s = new Secretaria();
        s.setLogin("secretaria");
        s.setSenha(encoder.encode(SENHA));
        s.setNome("Secretaria Acadêmica");
        secretarias.save(s);

        Curso es = cadastro.criarCurso(new CursoRequest("Engenharia de Software", 240));
        Professor ana = cadastro.criarProfessor(new UsuarioRequest("professor", SENHA, "Ana Lima", null));
        Professor carlos = cadastro.criarProfessor(new UsuarioRequest("carlos", SENHA, "Carlos Souza", null));

        disciplinas.criar(new DisciplinaRequest("Algoritmos", new BigDecimal("500"), es.getId(), ana.getId()));
        disciplinas.criar(new DisciplinaRequest("Banco de Dados", new BigDecimal("500"), es.getId(), ana.getId()));
        disciplinas.criar(new DisciplinaRequest("Engenharia de Requisitos", new BigDecimal("450"), es.getId(), carlos.getId()));
        disciplinas.criar(new DisciplinaRequest("Redes de Computadores", new BigDecimal("450"), es.getId(), carlos.getId()));
        disciplinas.criar(new DisciplinaRequest("Desenvolvimento Web", new BigDecimal("500"), es.getId(), ana.getId()));
        disciplinas.criar(new DisciplinaRequest("Inteligência Artificial", new BigDecimal("550"), es.getId(), carlos.getId()));
        disciplinas.criar(new DisciplinaRequest("Computação Gráfica", new BigDecimal("400"), es.getId(), carlos.getId()));

        cadastro.criarAluno(new UsuarioRequest("aluno", SENHA, "João Pereira", es.getId()));
        cadastro.criarAluno(new UsuarioRequest("maria", SENHA, "Maria Oliveira", es.getId()));
        cadastro.criarAluno(new UsuarioRequest("pedro", SENHA, "Pedro Santos", es.getId()));

        periodo.abrir("2027/1");
    }
}
