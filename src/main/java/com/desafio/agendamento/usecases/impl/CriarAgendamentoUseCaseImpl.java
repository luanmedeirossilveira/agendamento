package com.desafio.agendamento.usecases.impl;

import java.util.Objects;

import com.desafio.agendamento.entities.Agendamento;
import com.desafio.agendamento.usecases.ports.in.CriarAgendamentoUseCase;
import com.desafio.agendamento.usecases.ports.out.AgendamentoEventPublisher;
import com.desafio.agendamento.usecases.ports.out.AgendamentoRepositoryPort;

public class CriarAgendamentoUseCaseImpl implements CriarAgendamentoUseCase {

    private final AgendamentoRepositoryPort repository;
    private final AgendamentoEventPublisher eventPublisher;

    public CriarAgendamentoUseCaseImpl(
            AgendamentoRepositoryPort repository,
            AgendamentoEventPublisher eventPublisher) {
        this.repository = repository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public Agendamento criar(CriarAgendamentoCommand command) {
        Objects.requireNonNull(command, "command é obrigatório");

        Agendamento agendamento = Agendamento.criar(
                command.pacienteNome(),
                command.pacienteCpf(),
                command.dataAgendamento(),
                command.observacao());

        Agendamento salvo = repository.salvar(agendamento);

        eventPublisher.publicarAgendamentoCriado(salvo);

        return salvo;
    }
}
