package com.desafio.agendamento.frameworks.spring;

import com.desafio.agendamento.frameworks.config.TestcontainersConfiguration;
import org.springframework.boot.SpringApplication;

public class TestAgendamentoApplication {

	public static void main(String[] args) {
		SpringApplication.from(AgendamentoApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
