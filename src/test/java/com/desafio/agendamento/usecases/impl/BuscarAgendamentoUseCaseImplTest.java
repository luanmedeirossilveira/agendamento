package com.desafio.agendamento.usecases.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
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
import com.desafio.agendamento.usecases.ports.out.AgendamentoRepositoryPort;

@ExtendWith(MockitoExtension.class)
class BuscarAgendamentoUseCaseImplTest {

    @Mock
    private AgendamentoRepositoryPort repository;

    @InjectMocks
    private BuscarAgendamentoUseCaseImpl useCase;

    @Test
    @DisplayName("deve retornar o agendamento quando o id existe")
    void deveBuscarAgendamentoExistente() {
        UUID id = UUID.randomUUID();
        Agendamento agendamento = Agendamento.reconstituir(
                id,
                "Maria Silva",
                "12345678901",
                LocalDateTime.now().plusDays(1),
                StatusAgendamento.PENDENTE,
                null,
                LocalDateTime.now());
        when(repository.buscarPorId(id)).thenReturn(Optional.of(agendamento));

        Agendamento resultado = useCase.buscarPorId(id);

        assertThat(resultado).isSameAs(agendamento);
    }

    @Test
    @DisplayName("deve lançar AgendamentoNaoEncontradoException quando o id não existe")
    void deveLancarQuandoIdInexistente() {
        UUID id = UUID.randomUUID();
        when(repository.buscarPorId(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.buscarPorId(id))
                .isInstanceOf(AgendamentoNaoEncontradoException.class);
    }
}
