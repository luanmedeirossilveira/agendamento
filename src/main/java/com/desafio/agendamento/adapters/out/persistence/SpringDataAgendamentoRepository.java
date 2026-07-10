package com.desafio.agendamento.adapters.out.persistence;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.desafio.agendamento.entities.StatusAgendamento;

public interface SpringDataAgendamentoRepository
        extends JpaRepository<AgendamentoJpaEntity, UUID> {

    List<AgendamentoJpaEntity> findByStatus(StatusAgendamento status);
}
