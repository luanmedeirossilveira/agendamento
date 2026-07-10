package com.desafio.agendamento.usecases.ports.in;

import com.desafio.agendamento.entities.Agendamento;
import com.desafio.agendamento.entities.StatusAgendamento;
import com.desafio.agendamento.entities.pagination.PaginaResultado;
import com.desafio.agendamento.entities.pagination.PaginacaoQuery;

public interface ListarAgendamentosUseCase {

    PaginaResultado<Agendamento> listar(StatusAgendamento filtroStatus, PaginacaoQuery paginacao);
}
