package com.desafio.agendamento.usecases.exceptions;

import java.util.UUID;

public class AgendamentoNaoEncontradoException extends RuntimeException {

    private final UUID id;

    public AgendamentoNaoEncontradoException(UUID id) {
        super("Agendamento não encontrado: " + id);
        this.id = id;
    }

    public UUID getId() {
        return id;
    }
}
