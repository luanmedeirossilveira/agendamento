package com.desafio.agendamento.adapters.in.controller.dto;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Envelope padronizado de resposta da API, com {@code data}, {@code message} e {@code timestamp}.
 */
@Schema(description = "Envelope padrão de resposta da API")
public record ApiResponse<T>(
        @Schema(description = "Conteúdo da resposta; null em respostas de erro")
        T data,

        @Schema(description = "Mensagem descritiva do resultado", example = "Agendamento criado com sucesso")
        String message,

        @Schema(description = "Momento em que a resposta foi gerada", example = "2026-07-10T09:00:00")
        LocalDateTime timestamp) {

    public static <T> ApiResponse<T> of(T data, String message) {
        return new ApiResponse<>(data, message, LocalDateTime.now());
    }
}
