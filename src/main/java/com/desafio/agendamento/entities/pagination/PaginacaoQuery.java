package com.desafio.agendamento.entities.pagination;

public record PaginacaoQuery(int pagina, int tamanho) {

    public PaginacaoQuery {
        if (pagina < 0) {
            throw new IllegalArgumentException("pagina não pode ser negativa");
        }
        if (tamanho < 1) {
            throw new IllegalArgumentException("tamanho deve ser no mínimo 1");
        }
    }
}
