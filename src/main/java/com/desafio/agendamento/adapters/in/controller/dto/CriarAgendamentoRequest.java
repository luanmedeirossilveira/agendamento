package com.desafio.agendamento.adapters.in.controller.dto;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados para criação de um novo agendamento")
public record CriarAgendamentoRequest(
        @Schema(description = "Nome do paciente", example = "Maria Silva", minLength = 3, requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "pacienteNome é obrigatório")
        @Size(min = 3, message = "pacienteNome deve ter no mínimo 3 caracteres")
        String pacienteNome,

        @Schema(description = "CPF do paciente, apenas dígitos (11 caracteres)", example = "12345678901", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "pacienteCpf é obrigatório")
        @Pattern(regexp = "\\d{11}", message = "pacienteCpf deve conter exatamente 11 dígitos numéricos")
        String pacienteCpf,

        @Schema(description = "Data e hora do agendamento; não pode estar no passado", example = "2026-12-31T14:30:00", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "dataAgendamento é obrigatória")
        @FutureOrPresent(message = "dataAgendamento não pode estar no passado")
        LocalDateTime dataAgendamento,

        @Schema(description = "Observação opcional", example = "Paciente prefere período da tarde")
        String observacao) {
}
