package com.desafio.agendamento.usecases.impl;

import java.util.Objects;

import com.desafio.agendamento.entities.Agendamento;
import com.desafio.agendamento.usecases.exceptions.AgendamentoNaoEncontradoException;
import com.desafio.agendamento.usecases.ports.in.AtualizarStatusAgendamentoUseCase;
import com.desafio.agendamento.usecases.ports.out.AgendamentoRepositoryPort;

public class AtualizarStatusAgendamentoUseCaseImpl implements AtualizarStatusAgendamentoUseCase {

    private final AgendamentoRepositoryPort repository;

    public AtualizarStatusAgendamentoUseCaseImpl(AgendamentoRepositoryPort repository) {
        this.repository = repository;
    }

    @Override
    public Agendamento atualizarStatus(AtualizarStatusCommand command) {
        Objects.requireNonNull(command, "command é obrigatório");

        Agendamento agendamento = repository.buscarPorId(command.id())
                .orElseThrow(() -> new AgendamentoNaoEncontradoException(command.id()));

        agendamento.alterarStatus(command.novoStatus(), command.observacao());

        return repository.salvar(agendamento);
    }
}
