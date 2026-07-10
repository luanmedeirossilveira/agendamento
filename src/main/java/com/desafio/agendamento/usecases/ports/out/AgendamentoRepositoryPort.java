package com.desafio.agendamento.usecases.ports.out;

import java.util.Optional;
import java.util.UUID;

import com.desafio.agendamento.entities.Agendamento;
import com.desafio.agendamento.entities.StatusAgendamento;
import com.desafio.agendamento.entities.pagination.PaginaResultado;
import com.desafio.agendamento.entities.pagination.PaginacaoQuery;

public interface AgendamentoRepositoryPort {

    Agendamento salvar(Agendamento agendamento);

    Optional<Agendamento> buscarPorId(UUID id);

    PaginaResultado<Agendamento> listarTodos(PaginacaoQuery paginacao);

    PaginaResultado<Agendamento> listarPorStatus(StatusAgendamento status, PaginacaoQuery paginacao);
}
