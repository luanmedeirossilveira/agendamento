package com.desafio.agendamento.adapters.in.controller.dto;

import com.desafio.agendamento.entities.StatusAgendamento;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Dados para atualização do status de um agendamento")
public record AtualizarStatusRequest(
        @Schema(description = "Novo status do agendamento", example = "CONFIRMADO", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "status é obrigatório")
        StatusAgendamento status,

        @Schema(description = "Observação; obrigatória quando o novo status for CANCELADO", example = "Paciente solicitou cancelamento")
        String observacao) {
}
