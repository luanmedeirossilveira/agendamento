package com.desafio.agendamento.adapters.out.persistence;

import java.time.LocalDateTime;
import java.util.UUID;

import com.desafio.agendamento.entities.StatusAgendamento;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "agendamentos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AgendamentoJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String pacienteNome;

    @Column(nullable = false, length = 11)
    private String pacienteCpf;

    @Column(nullable = false)
    private LocalDateTime dataAgendamento;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusAgendamento status;

    @Column
    private String observacao;

    @Column(nullable = false, updatable = false)
    private LocalDateTime criadoEm;
}
