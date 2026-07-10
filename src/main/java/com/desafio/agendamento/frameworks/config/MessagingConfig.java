package com.desafio.agendamento.frameworks.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;

import com.desafio.agendamento.adapters.out.messaging.KafkaAgendamentoEventPublisher;
import com.desafio.agendamento.adapters.out.messaging.LoggingAgendamentoEventPublisher;
import com.desafio.agendamento.usecases.ports.out.AgendamentoEventPublisher;

@Configuration
public class MessagingConfig {

    private static final Logger log = LoggerFactory.getLogger(MessagingConfig.class);

    @Bean
    AgendamentoEventPublisher agendamentoEventPublisher(
            AgendamentoProperties properties,
            ObjectProvider<KafkaTemplate<String, Object>> kafkaTemplate) {

        if (properties.kafka().enabled()) {
            log.info("Publicação de eventos via Kafka habilitada (tópico: {})",
                    properties.kafka().topicoAgendamentoCriado());
            return new KafkaAgendamentoEventPublisher(
                    kafkaTemplate.getObject(),
                    properties.kafka().topicoAgendamentoCriado());
        }

        log.info("Publicação de eventos via Kafka desabilitada; usando publisher de log");
        return new LoggingAgendamentoEventPublisher();
    }
}
