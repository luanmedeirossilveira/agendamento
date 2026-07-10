package com.desafio.agendamento.frameworks.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties(prefix = "agendamento")
public record AgendamentoProperties(
        @DefaultValue Paginacao paginacao,
        @DefaultValue Kafka kafka) {

    public record Paginacao(
            @DefaultValue("20") int tamanhoPadrao,
            @DefaultValue("100") int tamanhoMaximo) {
    }

    public record Kafka(
            @DefaultValue("false") boolean enabled,
            @DefaultValue("agendamento-criado") String topicoAgendamentoCriado) {
    }
}
