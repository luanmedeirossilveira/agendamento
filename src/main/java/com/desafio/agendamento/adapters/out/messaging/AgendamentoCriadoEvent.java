package com.desafio.agendamento.adapters.out.messaging;

import java.time.LocalDateTime;
import java.util.UUID;

import com.desafio.agendamento.entities.Agendamento;
import com.desafio.agendamento.entities.StatusAgendamento;

public record AgendamentoCriadoEvent(
        UUID id,
        String pacienteNome,
        String pacienteCpf,
        LocalDateTime dataAgendamento,
        StatusAgendamento status,
        LocalDateTime criadoEm) {

    public static AgendamentoCriadoEvent from(Agendamento agendamento) {
        return new AgendamentoCriadoEvent(
                agendamento.getId(),
                agendamento.getPacienteNome(),
                agendamento.getPacienteCpf(),
                agendamento.getDataAgendamento(),
                agendamento.getStatus(),
                agendamento.getCriadoEm());
    }
}
