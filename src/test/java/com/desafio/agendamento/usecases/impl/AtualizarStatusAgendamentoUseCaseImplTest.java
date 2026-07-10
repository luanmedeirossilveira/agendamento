package com.desafio.agendamento.usecases.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.desafio.agendamento.entities.Agendamento;
import com.desafio.agendamento.entities.StatusAgendamento;
import com.desafio.agendamento.usecases.exceptions.AgendamentoNaoEncontradoException;
import com.desafio.agendamento.usecases.ports.in.AtualizarStatusAgendamentoUseCase.AtualizarStatusCommand;
import com.desafio.agendamento.usecases.ports.out.AgendamentoRepositoryPort;

@ExtendWith(MockitoExtension.class)
class AtualizarStatusAgendamentoUseCaseImplTest {

    @Mock
    private AgendamentoRepositoryPort repository;

    @InjectMocks
    private AtualizarStatusAgendamentoUseCaseImpl useCase;

    private Agendamento agendamentoComStatus(UUID id, StatusAgendamento status) {
        return Agendamento.reconstituir(
                id,
                "Maria Silva",
                "12345678901",
                LocalDateTime.now().plusDays(1),
                status,
                null,
                LocalDateTime.now());
    }

    @Test
    @DisplayName("deve atualizar o status para CONFIRMADO e persistir")
    void deveAtualizarStatusParaConfirmado() {
        UUID id = UUID.randomUUID();
        Agendamento agendamento = agendamentoComStatus(id, StatusAgendamento.PENDENTE);
        AtualizarStatusCommand command =
                new AtualizarStatusCommand(id, StatusAgendamento.CONFIRMADO, null);

        when(repository.buscarPorId(id)).thenReturn(Optional.of(agendamento));
        when(repository.salvar(any(Agendamento.class))).thenAnswer(inv -> inv.getArgument(0));

        Agendamento resultado = useCase.atualizarStatus(command);

        assertThat(resultado.getStatus()).isEqualTo(StatusAgendamento.CONFIRMADO);
        verify(repository).salvar(agendamento);
    }

    @Test
    @DisplayName("deve lançar AgendamentoNaoEncontradoException quando o id não existe")
    void deveLancarQuandoIdInexistente() {
        UUID id = UUID.randomUUID();
        AtualizarStatusCommand command =
                new AtualizarStatusCommand(id, StatusAgendamento.CONFIRMADO, null);
        when(repository.buscarPorId(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.atualizarStatus(command))
                .isInstanceOf(AgendamentoNaoEncontradoException.class);

        verify(repository, never()).salvar(any());
    }

    @Test
    @DisplayName("não deve alterar o status de um agendamento CANCELADO")
    void deveBloquearAlteracaoDeCancelado() {
        UUID id = UUID.randomUUID();
        Agendamento agendamento = agendamentoComStatus(id, StatusAgendamento.CANCELADO);
        AtualizarStatusCommand command =
                new AtualizarStatusCommand(id, StatusAgendamento.CONFIRMADO, null);
        when(repository.buscarPorId(id)).thenReturn(Optional.of(agendamento));

        assertThatThrownBy(() -> useCase.atualizarStatus(command))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("cancelado");

        verify(repository, never()).salvar(any());
    }

    @Test
    @DisplayName("deve exigir observacao ao cancelar um agendamento")
    void deveExigirObservacaoAoCancelar() {
        UUID id = UUID.randomUUID();
        Agendamento agendamento = agendamentoComStatus(id, StatusAgendamento.PENDENTE);
        AtualizarStatusCommand command =
                new AtualizarStatusCommand(id, StatusAgendamento.CANCELADO, "  ");
        when(repository.buscarPorId(id)).thenReturn(Optional.of(agendamento));

        assertThatThrownBy(() -> useCase.atualizarStatus(command))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("observacao");

        verify(repository, never()).salvar(any());
    }

    @Test
    @DisplayName("deve cancelar quando a observacao é informada")
    void deveCancelarComObservacao() {
        UUID id = UUID.randomUUID();
        Agendamento agendamento = agendamentoComStatus(id, StatusAgendamento.PENDENTE);
        AtualizarStatusCommand command =
                new AtualizarStatusCommand(id, StatusAgendamento.CANCELADO, "paciente desistiu");
        when(repository.buscarPorId(id)).thenReturn(Optional.of(agendamento));
        when(repository.salvar(any(Agendamento.class))).thenAnswer(inv -> inv.getArgument(0));

        Agendamento resultado = useCase.atualizarStatus(command);

        assertThat(resultado.getStatus()).isEqualTo(StatusAgendamento.CANCELADO);
        assertThat(resultado.getObservacao()).isEqualTo("paciente desistiu");
        verify(repository).salvar(agendamento);
    }
}
