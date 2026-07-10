package com.desafio.agendamento.adapters.out.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;

import com.desafio.agendamento.entities.Agendamento;
import com.desafio.agendamento.usecases.ports.out.AgendamentoEventPublisher;

public class KafkaAgendamentoEventPublisher implements AgendamentoEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(KafkaAgendamentoEventPublisher.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String topico;

    public KafkaAgendamentoEventPublisher(KafkaTemplate<String, Object> kafkaTemplate, String topico) {
        this.kafkaTemplate = kafkaTemplate;
        this.topico = topico;
    }

    @Override
    public void publicarAgendamentoCriado(Agendamento agendamento) {
        AgendamentoCriadoEvent evento = AgendamentoCriadoEvent.from(agendamento);
        kafkaTemplate.send(topico, agendamento.getId().toString(), evento)
                .whenComplete((resultado, erro) -> {
                    if (erro != null) {
                        log.error("Falha ao publicar agendamento-criado no tópico {} para o id {}",
                                topico, agendamento.getId(), erro);
                    } else {
                        log.info("Evento agendamento-criado publicado no tópico {} para o id {}",
                                topico, agendamento.getId());
                    }
                });
    }
}
