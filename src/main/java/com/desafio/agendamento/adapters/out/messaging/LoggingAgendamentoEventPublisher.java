package com.desafio.agendamento.adapters.out.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.desafio.agendamento.entities.Agendamento;
import com.desafio.agendamento.usecases.ports.out.AgendamentoEventPublisher;

public class LoggingAgendamentoEventPublisher implements AgendamentoEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(LoggingAgendamentoEventPublisher.class);

    @Override
    public void publicarAgendamentoCriado(Agendamento agendamento) {
        log.info("[evento] agendamento-criado (Kafka desabilitado) -> {}",
                AgendamentoCriadoEvent.from(agendamento));
    }
}
