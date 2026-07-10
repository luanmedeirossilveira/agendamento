package com.desafio.agendamento.adapters.out.persistence;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.desafio.agendamento.entities.StatusAgendamento;

public interface SpringDataAgendamentoRepository
        extends JpaRepository<AgendamentoJpaEntity, UUID> {

    Page<AgendamentoJpaEntity> findByStatus(StatusAgendamento status, Pageable pageable);
}
