package com.desafio.agendamento.usecases.ports.in;

import java.util.List;

import com.desafio.agendamento.entities.Agendamento;
import com.desafio.agendamento.entities.StatusAgendamento;

public interface ListarAgendamentosUseCase {

    List<Agendamento> listar(StatusAgendamento filtroStatus);
}
