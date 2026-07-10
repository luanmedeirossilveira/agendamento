package com.desafio.agendamento.entities;

public enum StatusAgendamento {

    PENDENTE,
    CONFIRMADO,
    CANCELADO;

    public boolean isCancelado() {
        return this == CANCELADO;
    }
}
