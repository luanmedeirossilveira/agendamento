package com.desafio.agendamento.usecases.ports.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.desafio.agendamento.entities.Agendamento;
import com.desafio.agendamento.entities.StatusAgendamento;

public interface AgendamentoRepositoryPort {

    Agendamento salvar(Agendamento agendamento);

    Optional<Agendamento> buscarPorId(UUID id);

    List<Agendamento> listarTodos();

    List<Agendamento> listarPorStatus(StatusAgendamento status);
}
