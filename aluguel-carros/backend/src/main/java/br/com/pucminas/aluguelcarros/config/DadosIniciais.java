package br.com.pucminas.aluguelcarros.config;

import br.com.pucminas.aluguelcarros.model.Agente;
import br.com.pucminas.aluguelcarros.model.Automovel;
import br.com.pucminas.aluguelcarros.model.TipoAgente;
import br.com.pucminas.aluguelcarros.repository.AgenteRepository;
import br.com.pucminas.aluguelcarros.repository.AutomovelRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Cria os agentes e alguns automóveis na primeira execução (senha: 123456). */
@Component
public class DadosIniciais implements CommandLineRunner {

    private final AgenteRepository agentes;
    private final AutomovelRepository automoveis;
    private final PasswordEncoder encoder;

    public DadosIniciais(AgenteRepository agentes, AutomovelRepository automoveis, PasswordEncoder encoder) {
        this.agentes = agentes;
        this.automoveis = automoveis;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (agentes.count() > 0) return;

        Agente locadora = agente("locadora", "Locadora Minas", "12.345.678/0001-90", TipoAgente.EMPRESA);
        agente("banco", "Banco Horizonte", "98.765.432/0001-10", TipoAgente.BANCO);

        automovel("MAT-001", 2023, "Volkswagen", "Polo", "QWE1A23", locadora);
        automovel("MAT-002", 2022, "Fiat", "Pulse", "RTY4B56", locadora);
        automovel("MAT-003", 2024, "Toyota", "Corolla", "UIO7C89", locadora);
    }

    private Agente agente(String login, String nome, String cnpj, TipoAgente tipo) {
        Agente a = new Agente();
        a.setLogin(login);
        a.setSenha(encoder.encode("123456"));
        a.setNome(nome);
        a.setCnpj(cnpj);
        a.setTipo(tipo);
        return agentes.save(a);
    }

    private void automovel(String matricula, int ano, String marca, String modelo, String placa, Agente dono) {
        Automovel a = new Automovel();
        a.setMatricula(matricula);
        a.setAno(ano);
        a.setMarca(marca);
        a.setModelo(modelo);
        a.setPlaca(placa);
        a.setProprietario(dono);
        automoveis.save(a);
    }
}
