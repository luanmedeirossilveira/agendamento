package com.desafio.agendamento.entities.pagination;

import java.util.List;

public record PaginaResultado<T>(
        List<T> conteudo,
        int pagina,
        int tamanho,
        long totalElementos,
        int totalPaginas) {

    public boolean primeira() {
        return pagina == 0;
    }

    public boolean ultima() {
        return pagina >= totalPaginas - 1;
    }
}
