package com.desafio.agendamento.adapters.in.controller;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.desafio.agendamento.adapters.in.controller.dto.AgendamentoResponse;
import com.desafio.agendamento.adapters.in.controller.dto.ApiResponse;
import com.desafio.agendamento.adapters.in.controller.dto.AtualizarStatusRequest;
import com.desafio.agendamento.adapters.in.controller.dto.CriarAgendamentoRequest;
import com.desafio.agendamento.adapters.in.controller.dto.PaginaResponse;
import com.desafio.agendamento.entities.Agendamento;
import com.desafio.agendamento.entities.StatusAgendamento;
import com.desafio.agendamento.entities.pagination.PaginaResultado;
import com.desafio.agendamento.entities.pagination.PaginacaoQuery;
import com.desafio.agendamento.frameworks.config.AgendamentoProperties;
import com.desafio.agendamento.usecases.ports.in.AtualizarStatusAgendamentoUseCase;
import com.desafio.agendamento.usecases.ports.in.AtualizarStatusAgendamentoUseCase.AtualizarStatusCommand;
import com.desafio.agendamento.usecases.ports.in.BuscarAgendamentoUseCase;
import com.desafio.agendamento.usecases.ports.in.CriarAgendamentoUseCase;
import com.desafio.agendamento.usecases.ports.in.CriarAgendamentoUseCase.CriarAgendamentoCommand;
import com.desafio.agendamento.usecases.ports.in.ListarAgendamentosUseCase;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping(path = "/api/v1/agendamentos", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Agendamentos", description = "Gestão de agendamentos domiciliares")
public class AgendamentoController {

    private final CriarAgendamentoUseCase criarAgendamentoUseCase;
    private final ListarAgendamentosUseCase listarAgendamentosUseCase;
    private final BuscarAgendamentoUseCase buscarAgendamentoUseCase;
    private final AtualizarStatusAgendamentoUseCase atualizarStatusAgendamentoUseCase;
    private final AgendamentoProperties properties;

    public AgendamentoController(
            CriarAgendamentoUseCase criarAgendamentoUseCase,
            ListarAgendamentosUseCase listarAgendamentosUseCase,
            BuscarAgendamentoUseCase buscarAgendamentoUseCase,
            AtualizarStatusAgendamentoUseCase atualizarStatusAgendamentoUseCase,
            AgendamentoProperties properties) {
        this.criarAgendamentoUseCase = criarAgendamentoUseCase;
        this.listarAgendamentosUseCase = listarAgendamentosUseCase;
        this.buscarAgendamentoUseCase = buscarAgendamentoUseCase;
        this.atualizarStatusAgendamentoUseCase = atualizarStatusAgendamentoUseCase;
        this.properties = properties;
    }

    @Operation(
            summary = "Criar agendamento",
            description = "Cria um agendamento com status inicial PENDENTE. A dataAgendamento não pode estar no passado.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "201", description = "Agendamento criado com sucesso")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400", description = "Dados inválidos ou data no passado",
            content = @io.swagger.v3.oas.annotations.media.Content)
    @PostMapping
    public ResponseEntity<ApiResponse<AgendamentoResponse>> criar(
            @Valid @RequestBody CriarAgendamentoRequest request) {

        Agendamento agendamento = criarAgendamentoUseCase.criar(
                new CriarAgendamentoCommand(
                        request.pacienteNome(),
                        request.pacienteCpf(),
                        request.dataAgendamento(),
                        request.observacao()));

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.of(
                        AgendamentoResponse.from(agendamento),
                        "Agendamento criado com sucesso"));
    }

    @Operation(
            summary = "Listar agendamentos",
            description = "Lista os agendamentos de forma paginada, com filtro opcional por status. "
                    + "Quando 'tamanho' não é informado, usa o padrão configurado; o valor é limitado ao máximo permitido.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", description = "Lista retornada com sucesso")
    @GetMapping
    public ResponseEntity<ApiResponse<PaginaResponse<AgendamentoResponse>>> listar(
            @Parameter(description = "Filtra por status (opcional)", example = "PENDENTE")
            @RequestParam(required = false) StatusAgendamento status,
            @Parameter(description = "Índice da página (base 0)", example = "0")
            @RequestParam(defaultValue = "0") int pagina,
            @Parameter(description = "Itens por página (opcional; usa o padrão configurado se ausente)", example = "20")
            @RequestParam(required = false) Integer tamanho) {

        PaginacaoQuery paginacao = new PaginacaoQuery(Math.max(pagina, 0), resolverTamanho(tamanho));

        PaginaResultado<Agendamento> resultado = listarAgendamentosUseCase.listar(status, paginacao);
        PaginaResponse<AgendamentoResponse> resposta =
                PaginaResponse.of(resultado, AgendamentoResponse::from);

        return ResponseEntity.ok(
                ApiResponse.of(resposta, "Agendamentos listados com sucesso"));
    }

    private int resolverTamanho(Integer tamanho) {
        int solicitado = tamanho == null ? properties.paginacao().tamanhoPadrao() : tamanho;
        if (solicitado < 1) {
            solicitado = properties.paginacao().tamanhoPadrao();
        }
        return Math.min(solicitado, properties.paginacao().tamanhoMaximo());
    }

    @Operation(summary = "Buscar agendamento por ID")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", description = "Agendamento encontrado")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404", description = "Agendamento não encontrado",
            content = @io.swagger.v3.oas.annotations.media.Content)
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AgendamentoResponse>> buscarPorId(
            @Parameter(description = "ID do agendamento", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
            @PathVariable UUID id) {
        Agendamento agendamento = buscarAgendamentoUseCase.buscarPorId(id);

        return ResponseEntity.ok(
                ApiResponse.of(
                        AgendamentoResponse.from(agendamento),
                        "Agendamento encontrado"));
    }

    @Operation(
            summary = "Atualizar status do agendamento",
            description = "Atualiza o status. Um agendamento CANCELADO não pode ser alterado; "
                    + "ao cancelar, a observacao é obrigatória.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", description = "Status atualizado com sucesso")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400", description = "Requisição inválida (ex.: observacao ausente ao cancelar)",
            content = @io.swagger.v3.oas.annotations.media.Content)
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404", description = "Agendamento não encontrado",
            content = @io.swagger.v3.oas.annotations.media.Content)
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "409", description = "Agendamento já cancelado não pode ser alterado",
            content = @io.swagger.v3.oas.annotations.media.Content)
    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<AgendamentoResponse>> atualizarStatus(
            @Parameter(description = "ID do agendamento", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
            @PathVariable UUID id,
            @Valid @RequestBody AtualizarStatusRequest request) {

        Agendamento agendamento = atualizarStatusAgendamentoUseCase.atualizarStatus(
                new AtualizarStatusCommand(id, request.status(), request.observacao()));

        return ResponseEntity.ok(
                ApiResponse.of(
                        AgendamentoResponse.from(agendamento),
                        "Status atualizado com sucesso"));
    }
}
