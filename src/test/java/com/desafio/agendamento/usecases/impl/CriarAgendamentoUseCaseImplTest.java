package com.desafio.agendamento.usecases.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.desafio.agendamento.entities.Agendamento;
import com.desafio.agendamento.entities.StatusAgendamento;
import com.desafio.agendamento.usecases.ports.in.CriarAgendamentoUseCase.CriarAgendamentoCommand;
import com.desafio.agendamento.usecases.ports.out.AgendamentoEventPublisher;
import com.desafio.agendamento.usecases.ports.out.AgendamentoRepositoryPort;

@ExtendWith(MockitoExtension.class)
class CriarAgendamentoUseCaseImplTest {

    @Mock
    private AgendamentoRepositoryPort repository;

    @Mock
    private AgendamentoEventPublisher eventPublisher;

    @InjectMocks
    private CriarAgendamentoUseCaseImpl useCase;

    @Test
    @DisplayName("deve criar um agendamento com status PENDENTE e id/criadoEm preenchidos")
    void deveCriarAgendamentoComSucesso() {
        CriarAgendamentoCommand command = new CriarAgendamentoCommand(
                "Maria Silva",
                "12345678901",
                LocalDateTime.now().plusDays(1),
                "primeira consulta");
        when(repository.salvar(any(Agendamento.class))).thenAnswer(inv -> inv.getArgument(0));

        Agendamento resultado = useCase.criar(command);

        assertThat(resultado.getId()).isNotNull();
        assertThat(resultado.getCriadoEm()).isNotNull();
        assertThat(resultado.getStatus()).isEqualTo(StatusAgendamento.PENDENTE);
        assertThat(resultado.getPacienteNome()).isEqualTo("Maria Silva");
        assertThat(resultado.getPacienteCpf()).isEqualTo("12345678901");
        assertThat(resultado.getDataAgendamento()).isEqualTo(command.dataAgendamento());

        ArgumentCaptor<Agendamento> captor = ArgumentCaptor.forClass(Agendamento.class);
        verify(repository).salvar(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo(StatusAgendamento.PENDENTE);

        verify(eventPublisher).publicarAgendamentoCriado(resultado);
    }

    @Test
    @DisplayName("deve rejeitar criação com dataAgendamento no passado e não persistir")
    void deveRejeitarDataNoPassado() {
        CriarAgendamentoCommand command = new CriarAgendamentoCommand(
                "Maria Silva",
                "12345678901",
                LocalDateTime.now().minusDays(1),
                null);

        assertThatThrownBy(() -> useCase.criar(command))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("passado");

        verify(repository, never()).salvar(any());
        verify(eventPublisher, never()).publicarAgendamentoCriado(any());
    }

    @Test
    @DisplayName("deve rejeitar command nulo")
    void deveRejeitarCommandNulo() {
        assertThatThrownBy(() -> useCase.criar(null))
                .isInstanceOf(NullPointerException.class);

        verify(repository, never()).salvar(any());
    }
}
