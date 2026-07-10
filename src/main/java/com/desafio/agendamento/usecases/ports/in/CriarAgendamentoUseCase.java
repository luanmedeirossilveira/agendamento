package com.desafio.agendamento.usecases.ports.in;

import java.time.LocalDateTime;

import com.desafio.agendamento.entities.Agendamento;

public interface CriarAgendamentoUseCase {

    Agendamento criar(CriarAgendamentoCommand command);

    record CriarAgendamentoCommand(
            String pacienteNome,
            String pacienteCpf,
            LocalDateTime dataAgendamento,
            String observacao) {}
}
