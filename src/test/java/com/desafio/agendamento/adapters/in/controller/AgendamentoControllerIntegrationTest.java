package com.desafio.agendamento.adapters.in.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import com.desafio.agendamento.frameworks.spring.AgendamentoApplication;
import com.jayway.jsonpath.JsonPath;

@SpringBootTest(classes = AgendamentoApplication.class)
@AutoConfigureMockMvc
@Transactional
class AgendamentoControllerIntegrationTest {

    private static final String BASE = "/api/v1/agendamentos";

    @Autowired
    private MockMvc mockMvc;

    private String criarPayload(String nome, String cpf, LocalDateTime data, String observacao) {
        String obs = observacao == null ? "null" : "\"" + observacao + "\"";
        return """
                {"pacienteNome":"%s","pacienteCpf":"%s","dataAgendamento":"%s","observacao":%s}"""
                .formatted(nome, cpf, data, obs);
    }

    private String criarAgendamentoRetornandoId(String nome) throws Exception {
        MvcResult resultado = mockMvc.perform(post(BASE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(criarPayload(nome, "12345678901", LocalDateTime.now().plusDays(1), null)))
                .andExpect(status().isCreated())
                .andReturn();
        return JsonPath.read(resultado.getResponse().getContentAsString(), "$.data.id");
    }

    private ResultActions atualizarStatus(String id, String status, String observacao) throws Exception {
        String obs = observacao == null ? "null" : "\"" + observacao + "\"";
        String body = "{\"status\":\"%s\",\"observacao\":%s}".formatted(status, obs);
        return mockMvc.perform(patch(BASE + "/" + id + "/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    @Test
    @DisplayName("POST deve criar agendamento com status PENDENTE e envelope padrão")
    void deveCriarAgendamento() throws Exception {
        mockMvc.perform(post(BASE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(criarPayload("Franciele Dias", "01234567890",
                                LocalDateTime.now().plusDays(1), "primeira consulta")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").isNotEmpty())
                .andExpect(jsonPath("$.data.status").value("PENDENTE"))
                .andExpect(jsonPath("$.data.criadoEm").isNotEmpty())
                .andExpect(jsonPath("$.message").value("Agendamento criado com sucesso"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    @Test
    @DisplayName("POST deve rejeitar dataAgendamento no passado")
    void deveRejeitarDataNoPassado() throws Exception {
        mockMvc.perform(post(BASE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(criarPayload("Franciele Dias", "01234567890",
                                LocalDateTime.now().minusDays(1), null)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST deve rejeitar CPF inválido com erro de validação de campo")
    void deveRejeitarCpfInvalido() throws Exception {
        mockMvc.perform(post(BASE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(criarPayload("Franciele Dias", "123", LocalDateTime.now().plusDays(1), null)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.data[0].campo").value("pacienteCpf"));
    }

    @Test
    @DisplayName("GET por id deve retornar o agendamento criado")
    void deveBuscarPorId() throws Exception {
        String id = criarAgendamentoRetornandoId("Joao Souza");

        mockMvc.perform(get(BASE + "/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(id))
                .andExpect(jsonPath("$.data.pacienteNome").value("Joao Souza"));
    }

    @Test
    @DisplayName("GET por id inexistente deve retornar 404")
    void deveRetornar404ParaIdInexistente() throws Exception {
        mockMvc.perform(get(BASE + "/" + UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET deve retornar listagem paginada")
    void deveListarComPaginacao() throws Exception {
        criarAgendamentoRetornandoId("Ana Lima");
        criarAgendamentoRetornandoId("Bruno Dias");

        mockMvc.perform(get(BASE).param("pagina", "0").param("tamanho", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.conteudo.length()").value(2))
                .andExpect(jsonPath("$.data.pagina").value(0))
                .andExpect(jsonPath("$.data.tamanho").value(10))
                .andExpect(jsonPath("$.data.totalElementos").value(2))
                .andExpect(jsonPath("$.data.ultima").value(true));
    }

    @Test
    @DisplayName("GET deve respeitar o filtro por status")
    void deveFiltrarPorStatus() throws Exception {
        String id = criarAgendamentoRetornandoId("Carla Nunes");
        criarAgendamentoRetornandoId("Diego Melo");
        atualizarStatus(id, "CONFIRMADO", null).andExpect(status().isOk());

        mockMvc.perform(get(BASE).param("status", "CONFIRMADO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.conteudo.length()").value(1))
                .andExpect(jsonPath("$.data.conteudo[0].id").value(id));
    }

    @Test
    @DisplayName("PATCH deve atualizar status para CONFIRMADO")
    void deveAtualizarStatusParaConfirmado() throws Exception {
        String id = criarAgendamentoRetornandoId("Eva Prado");

        atualizarStatus(id, "CONFIRMADO", null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("CONFIRMADO"));
    }

    @Test
    @DisplayName("PATCH deve exigir observacao ao cancelar")
    void deveExigirObservacaoAoCancelar() throws Exception {
        String id = criarAgendamentoRetornandoId("Felipe Rocha");

        atualizarStatus(id, "CANCELADO", null)
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PATCH não deve alterar agendamento já CANCELADO")
    void naoDeveAlterarAgendamentoCancelado() throws Exception {
        String id = criarAgendamentoRetornandoId("Gabi Costa");
        atualizarStatus(id, "CANCELADO", "paciente desistiu")
                .andExpect(status().isOk());

        atualizarStatus(id, "CONFIRMADO", null)
                .andExpect(status().isConflict());
    }
}
