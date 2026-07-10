package com.desafio.agendamento.frameworks.spring;

import com.desafio.agendamento.frameworks.config.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class AgendamentoTests {

	@Test
	void contextLoads() {
	}

}
