package com.desafio.agendamento.usecases.ports.in;

import java.util.UUID;

import com.desafio.agendamento.entities.Agendamento;

public interface BuscarAgendamentoUseCase {

    Agendamento buscarPorId(UUID id);
}
