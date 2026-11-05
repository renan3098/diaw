package br.com.pucminas.aluguelcarros;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Testa o fluxo principal: cadastro -> login -> pedido -> aprovação pelo banco (contrato de crédito). */
@SpringBootTest
@AutoConfigureMockMvc
class FluxoPedidoIntegrationTest {

    @Autowired
    MockMvc mvc;

    private MockHttpSession login(String login) throws Exception {
        MockHttpSession session = new MockHttpSession();
        mvc.perform(post("/api/auth/login").session(session).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\":\"" + login + "\",\"senha\":\"123456\"}"))
                .andExpect(status().isOk());
        return session;
    }

    @Test
    void fluxoCompleto() throws Exception {
        // Sem login, a API é bloqueada
        mvc.perform(get("/api/pedidos")).andExpect(status().isUnauthorized());

        // Cadastro com 4 rendimentos é recusado; com 1 é aceito
        String rendimento = "{\"entidadeEmpregadora\":\"Empresa X\",\"valor\":3000}";
        String cadastro = """
                {"login":"maria","senha":"123456","nome":"Maria","rg":"MG-1","cpf":"123.456.789-00","rendimentos":[%s]}
                """;
        mvc.perform(post("/api/auth/cadastro").contentType(MediaType.APPLICATION_JSON)
                        .content(cadastro.formatted(String.join(",", rendimento, rendimento, rendimento, rendimento))))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/auth/cadastro").contentType(MediaType.APPLICATION_JSON)
                        .content(cadastro.formatted(rendimento)))
                .andExpect(status().isCreated());

        MockHttpSession cliente = login("maria");
        mvc.perform(post("/api/pedidos").session(cliente).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"automovelId\":1,\"dataInicio\":\"2030-01-10\",\"dataFim\":\"2030-01-15\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDENTE"));

        // Cliente não pode avaliar o próprio pedido
        mvc.perform(post("/api/pedidos/1/avaliar").session(cliente).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"aprovado\":true}"))
                .andExpect(status().isForbidden());

        // Banco aprova -> contrato de crédito gerado
        mvc.perform(post("/api/pedidos/1/avaliar").session(login("banco")).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"aprovado\":true,\"parecer\":\"Renda compatível\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APROVADO"))
                .andExpect(jsonPath("$.contrato.credito").value(true));

        // Pedido aprovado não pode mais ser cancelado
        mvc.perform(post("/api/pedidos/1/cancelar").session(cliente)).andExpect(status().isBadRequest());
    }
}
