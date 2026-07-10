package com.desafio.agendamento.usecases.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.desafio.agendamento.entities.Agendamento;
import com.desafio.agendamento.entities.StatusAgendamento;
import com.desafio.agendamento.usecases.ports.out.AgendamentoRepositoryPort;

@ExtendWith(MockitoExtension.class)
class ListarAgendamentosUseCaseImplTest {

    @Mock
    private AgendamentoRepositoryPort repository;

    @InjectMocks
    private ListarAgendamentosUseCaseImpl useCase;

    private Agendamento agendamentoComStatus(StatusAgendamento status) {
        return Agendamento.reconstituir(
                UUID.randomUUID(),
                "Maria Silva",
                "12345678901",
                LocalDateTime.now().plusDays(1),
                status,
                null,
                LocalDateTime.now());
    }

    @Test
    @DisplayName("deve listar todos os agendamentos quando o filtro é nulo")
    void deveListarTodosSemFiltro() {
        List<Agendamento> todos = List.of(
                agendamentoComStatus(StatusAgendamento.PENDENTE),
                agendamentoComStatus(StatusAgendamento.CONFIRMADO));
        when(repository.listarTodos()).thenReturn(todos);

        List<Agendamento> resultado = useCase.listar(null);

        assertThat(resultado).isEqualTo(todos);
        verify(repository).listarTodos();
        verify(repository, never()).listarPorStatus(any());
    }

    @Test
    @DisplayName("deve filtrar por status quando o filtro é informado")
    void deveFiltrarPorStatus() {
        List<Agendamento> confirmados = List.of(agendamentoComStatus(StatusAgendamento.CONFIRMADO));
        when(repository.listarPorStatus(StatusAgendamento.CONFIRMADO)).thenReturn(confirmados);

        List<Agendamento> resultado = useCase.listar(StatusAgendamento.CONFIRMADO);

        assertThat(resultado).isEqualTo(confirmados);
        verify(repository).listarPorStatus(StatusAgendamento.CONFIRMADO);
        verify(repository, never()).listarTodos();
    }
}
