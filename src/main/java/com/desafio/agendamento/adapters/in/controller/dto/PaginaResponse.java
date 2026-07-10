package com.desafio.agendamento.adapters.in.controller.dto;

import java.util.List;
import java.util.function.Function;

import com.desafio.agendamento.entities.pagination.PaginaResultado;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Página de resultados com metadados de paginação")
public record PaginaResponse<T>(
        @Schema(description = "Itens da página atual")
        List<T> conteudo,

        @Schema(description = "Índice da página atual (base 0)", example = "0")
        int pagina,

        @Schema(description = "Quantidade de itens por página", example = "20")
        int tamanho,

        @Schema(description = "Total de itens em todas as páginas", example = "42")
        long totalElementos,

        @Schema(description = "Total de páginas", example = "3")
        int totalPaginas,

        @Schema(description = "Indica se é a última página", example = "false")
        boolean ultima) {

    public static <S, T> PaginaResponse<T> of(PaginaResultado<S> origem, Function<S, T> mapper) {
        return new PaginaResponse<>(
                origem.conteudo().stream().map(mapper).toList(),
                origem.pagina(),
                origem.tamanho(),
                origem.totalElementos(),
                origem.totalPaginas(),
                origem.ultima());
    }
}
