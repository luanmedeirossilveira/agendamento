package com.desafio.agendamento.adapters.in.controller.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import com.desafio.agendamento.entities.Agendamento;
import com.desafio.agendamento.entities.StatusAgendamento;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Representação de um agendamento")
public record AgendamentoResponse(
        @Schema(description = "Identificador único", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        UUID id,

        @Schema(description = "Nome do paciente", example = "Maria Silva")
        String pacienteNome,

        @Schema(description = "CPF do paciente", example = "12345678901")
        String pacienteCpf,

        @Schema(description = "Data e hora do agendamento", example = "2026-12-31T14:30:00")
        LocalDateTime dataAgendamento,

        @Schema(description = "Status atual do agendamento", example = "PENDENTE")
        StatusAgendamento status,

        @Schema(description = "Observação", example = "Paciente prefere período da tarde")
        String observacao,

        @Schema(description = "Data e hora de criação, preenchida automaticamente", example = "2026-07-10T09:00:00")
        LocalDateTime criadoEm) {

    public static AgendamentoResponse from(Agendamento agendamento) {
        return new AgendamentoResponse(
                agendamento.getId(),
                agendamento.getPacienteNome(),
                agendamento.getPacienteCpf(),
                agendamento.getDataAgendamento(),
                agendamento.getStatus(),
                agendamento.getObservacao(),
                agendamento.getCriadoEm());
    }
}
