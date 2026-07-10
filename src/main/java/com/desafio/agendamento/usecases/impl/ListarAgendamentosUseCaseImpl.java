package com.desafio.agendamento.usecases.impl;

import java.util.Objects;

import com.desafio.agendamento.entities.Agendamento;
import com.desafio.agendamento.entities.StatusAgendamento;
import com.desafio.agendamento.entities.pagination.PaginaResultado;
import com.desafio.agendamento.entities.pagination.PaginacaoQuery;
import com.desafio.agendamento.usecases.ports.in.ListarAgendamentosUseCase;
import com.desafio.agendamento.usecases.ports.out.AgendamentoRepositoryPort;

public class ListarAgendamentosUseCaseImpl implements ListarAgendamentosUseCase {

    private final AgendamentoRepositoryPort repository;

    public ListarAgendamentosUseCaseImpl(AgendamentoRepositoryPort repository) {
        this.repository = repository;
    }

    @Override
    public PaginaResultado<Agendamento> listar(StatusAgendamento filtroStatus, PaginacaoQuery paginacao) {
        Objects.requireNonNull(paginacao, "paginacao é obrigatória");

        if (filtroStatus == null) {
            return repository.listarTodos(paginacao);
        }
        return repository.listarPorStatus(filtroStatus, paginacao);
    }
}
