package com.desafio.agendamento.usecases.impl;

import java.util.UUID;

import com.desafio.agendamento.entities.Agendamento;
import com.desafio.agendamento.usecases.exceptions.AgendamentoNaoEncontradoException;
import com.desafio.agendamento.usecases.ports.in.BuscarAgendamentoUseCase;
import com.desafio.agendamento.usecases.ports.out.AgendamentoRepositoryPort;

public class BuscarAgendamentoUseCaseImpl implements BuscarAgendamentoUseCase {

    private final AgendamentoRepositoryPort repository;

    public BuscarAgendamentoUseCaseImpl(AgendamentoRepositoryPort repository) {
        this.repository = repository;
    }

    @Override
    public Agendamento buscarPorId(UUID id) {
        return repository.buscarPorId(id)
                .orElseThrow(() -> new AgendamentoNaoEncontradoException(id));
    }
}
