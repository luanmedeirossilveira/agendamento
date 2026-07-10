package com.desafio.agendamento.frameworks.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI agendamentoOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API de Agendamentos Domiciliares")
                        .version("v1")
                        .description("""
                                Microserviço de gestão de agendamentos domiciliares.

                                Permite criar, listar, buscar por ID e atualizar o status de agendamentos.
                                Todas as respostas (pode ser de sucesso ou de erro) usam o envelope padrão \
                                `{ data, message, timestamp }`.""")
                        .contact(new Contact().name("Desafio Técnico - Agendamento"))
                        .license(new License().name("MIT")));
    }
}
