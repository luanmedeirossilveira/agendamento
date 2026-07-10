package com.desafio.agendamento.frameworks.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.desafio.agendamento.usecases.impl.AtualizarStatusAgendamentoUseCaseImpl;
import com.desafio.agendamento.usecases.impl.BuscarAgendamentoUseCaseImpl;
import com.desafio.agendamento.usecases.impl.CriarAgendamentoUseCaseImpl;
import com.desafio.agendamento.usecases.impl.ListarAgendamentosUseCaseImpl;
import com.desafio.agendamento.usecases.ports.in.AtualizarStatusAgendamentoUseCase;
import com.desafio.agendamento.usecases.ports.in.BuscarAgendamentoUseCase;
import com.desafio.agendamento.usecases.ports.in.CriarAgendamentoUseCase;
import com.desafio.agendamento.usecases.ports.in.ListarAgendamentosUseCase;
import com.desafio.agendamento.usecases.ports.out.AgendamentoEventPublisher;
import com.desafio.agendamento.usecases.ports.out.AgendamentoRepositoryPort;

@Configuration
public class UseCaseConfig {

    @Bean
    CriarAgendamentoUseCase criarAgendamentoUseCase(
            AgendamentoRepositoryPort repository,
            AgendamentoEventPublisher eventPublisher) {
        return new CriarAgendamentoUseCaseImpl(repository, eventPublisher);
    }

    @Bean
    ListarAgendamentosUseCase listarAgendamentosUseCase(AgendamentoRepositoryPort repository) {
        return new ListarAgendamentosUseCaseImpl(repository);
    }

    @Bean
    BuscarAgendamentoUseCase buscarAgendamentoUseCase(AgendamentoRepositoryPort repository) {
        return new BuscarAgendamentoUseCaseImpl(repository);
    }

    @Bean
    AtualizarStatusAgendamentoUseCase atualizarStatusAgendamentoUseCase(
            AgendamentoRepositoryPort repository) {
        return new AtualizarStatusAgendamentoUseCaseImpl(repository);
    }
}
