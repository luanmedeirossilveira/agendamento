package com.desafio.agendamento.frameworks.spring;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.desafio.agendamento")
@ConfigurationPropertiesScan(basePackages = "com.desafio.agendamento.frameworks.config")
@EnableJpaRepositories(basePackages = "com.desafio.agendamento.adapters.out.persistence")
@EntityScan(basePackages = "com.desafio.agendamento.adapters.out.persistence")
public class AgendamentoApplication {

	public static void main(String[] args) {
		SpringApplication.run(AgendamentoApplication.class, args);
	}

}
