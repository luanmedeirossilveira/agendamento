package com.desafio.agendamento.usecases.impl;

import java.util.List;

import com.desafio.agendamento.entities.Agendamento;
import com.desafio.agendamento.entities.StatusAgendamento;
import com.desafio.agendamento.usecases.ports.in.ListarAgendamentosUseCase;
import com.desafio.agendamento.usecases.ports.out.AgendamentoRepositoryPort;

public class ListarAgendamentosUseCaseImpl implements ListarAgendamentosUseCase {

    private final AgendamentoRepositoryPort repository;

    public ListarAgendamentosUseCaseImpl(AgendamentoRepositoryPort repository) {
        this.repository = repository;
    }

    @Override
    public List<Agendamento> listar(StatusAgendamento filtroStatus) {
        if (filtroStatus == null) {
            return repository.listarTodos();
        }
        return repository.listarPorStatus(filtroStatus);
    }
}
