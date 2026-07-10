package com.desafio.agendamento.usecases.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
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
import com.desafio.agendamento.entities.pagination.PaginaResultado;
import com.desafio.agendamento.entities.pagination.PaginacaoQuery;
import com.desafio.agendamento.usecases.ports.out.AgendamentoRepositoryPort;

@ExtendWith(MockitoExtension.class)
class ListarAgendamentosUseCaseImplTest {

    @Mock
    private AgendamentoRepositoryPort repository;

    @InjectMocks
    private ListarAgendamentosUseCaseImpl useCase;

    private final PaginacaoQuery paginacao = new PaginacaoQuery(0, 20);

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

    private PaginaResultado<Agendamento> pagina(List<Agendamento> conteudo) {
        return new PaginaResultado<>(conteudo, 0, 20, conteudo.size(), 1);
    }

    @Test
    @DisplayName("deve listar todos os agendamentos quando o filtro é nulo")
    void deveListarTodosSemFiltro() {
        PaginaResultado<Agendamento> todos = pagina(List.of(
                agendamentoComStatus(StatusAgendamento.PENDENTE),
                agendamentoComStatus(StatusAgendamento.CONFIRMADO)));
        when(repository.listarTodos(paginacao)).thenReturn(todos);

        PaginaResultado<Agendamento> resultado = useCase.listar(null, paginacao);

        assertThat(resultado).isEqualTo(todos);
        verify(repository).listarTodos(paginacao);
        verify(repository, never()).listarPorStatus(any(), any());
    }

    @Test
    @DisplayName("deve filtrar por status quando o filtro é informado")
    void deveFiltrarPorStatus() {
        PaginaResultado<Agendamento> confirmados =
                pagina(List.of(agendamentoComStatus(StatusAgendamento.CONFIRMADO)));
        when(repository.listarPorStatus(StatusAgendamento.CONFIRMADO, paginacao)).thenReturn(confirmados);

        PaginaResultado<Agendamento> resultado = useCase.listar(StatusAgendamento.CONFIRMADO, paginacao);

        assertThat(resultado).isEqualTo(confirmados);
        verify(repository).listarPorStatus(StatusAgendamento.CONFIRMADO, paginacao);
        verify(repository, never()).listarTodos(any());
    }

    @Test
    @DisplayName("deve propagar a paginação recebida para o repositório")
    void devePropagarPaginacao() {
        PaginacaoQuery outraPagina = new PaginacaoQuery(2, 5);
        when(repository.listarTodos(eq(outraPagina))).thenReturn(pagina(List.of()));

        useCase.listar(null, outraPagina);

        verify(repository).listarTodos(outraPagina);
    }
}
