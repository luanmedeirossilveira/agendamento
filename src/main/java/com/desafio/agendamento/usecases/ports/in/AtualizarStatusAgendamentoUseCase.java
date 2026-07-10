package com.desafio.agendamento.usecases.ports.in;

import java.util.UUID;

import com.desafio.agendamento.entities.Agendamento;
import com.desafio.agendamento.entities.StatusAgendamento;

public interface AtualizarStatusAgendamentoUseCase {

    Agendamento atualizarStatus(AtualizarStatusCommand command);

    record AtualizarStatusCommand(
            UUID id,
            StatusAgendamento novoStatus,
            String observacao) {}
}
