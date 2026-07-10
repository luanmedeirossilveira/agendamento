package com.desafio.agendamento.entities;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

import lombok.EqualsAndHashCode;
import lombok.Getter;

@Getter
@EqualsAndHashCode(of = "id")
public final class Agendamento {

    public static final int NOME_TAMANHO_MINIMO = 3;
    public static final int CPF_TAMANHO = 11;

    private final UUID id;
    private final String pacienteNome;
    private final String pacienteCpf;
    private final LocalDateTime dataAgendamento;
    private final LocalDateTime criadoEm;

    private StatusAgendamento status;
    private String observacao;

    private Agendamento(
            UUID id,
            String pacienteNome,
            String pacienteCpf,
            LocalDateTime dataAgendamento,
            StatusAgendamento status,
            String observacao,
            LocalDateTime criadoEm) {

        validarNome(pacienteNome);
        validarCpf(pacienteCpf);

        this.id = Objects.requireNonNull(id, "id é obrigatório");
        this.status = Objects.requireNonNull(status, "status é obrigatório");
        this.criadoEm = Objects.requireNonNull(criadoEm, "criadoEm é obrigatório");
        this.dataAgendamento = Objects.requireNonNull(dataAgendamento, "dataAgendamento é obrigatória");
        this.pacienteNome = pacienteNome.trim();
        this.pacienteCpf = pacienteCpf;
        this.observacao = observacao;
    }

    public static Agendamento criar(
            String pacienteNome,
            String pacienteCpf,
            LocalDateTime dataAgendamento,
            String observacao) {

        validarDataNaoNoPassado(dataAgendamento);

        return new Agendamento(
                UUID.randomUUID(),
                pacienteNome,
                pacienteCpf,
                dataAgendamento,
                StatusAgendamento.PENDENTE,
                observacao,
                LocalDateTime.now());
    }

    public static Agendamento reconstituir(
            UUID id,
            String pacienteNome,
            String pacienteCpf,
            LocalDateTime dataAgendamento,
            StatusAgendamento status,
            String observacao,
            LocalDateTime criadoEm) {

        return new Agendamento(
                id, pacienteNome, pacienteCpf, dataAgendamento, status, observacao, criadoEm);
    }

    public void alterarStatus(StatusAgendamento novoStatus, String observacao) {
        Objects.requireNonNull(novoStatus, "novoStatus é obrigatório");

        if (this.status.isCancelado()) {
            throw new IllegalStateException(
                    "não é possível alterar o status de um agendamento cancelado");
        }

        if (novoStatus.isCancelado()) {
            if (observacao == null || observacao.isBlank()) {
                throw new IllegalArgumentException(
                        "observacao é obrigatória para cancelar um agendamento");
            }
            this.observacao = observacao.trim();
        }

        this.status = novoStatus;
    }

    private static void validarNome(String pacienteNome) {
        if (pacienteNome == null || pacienteNome.trim().length() < NOME_TAMANHO_MINIMO) {
            throw new IllegalArgumentException(
                    "pacienteNome deve ter no mínimo " + NOME_TAMANHO_MINIMO + " caracteres");
        }
    }

    private static void validarCpf(String pacienteCpf) {
        if (pacienteCpf == null
                || pacienteCpf.length() != CPF_TAMANHO
                || !pacienteCpf.chars().allMatch(Character::isDigit)) {
            throw new IllegalArgumentException(
                    "pacienteCpf deve conter exatamente " + CPF_TAMANHO + " dígitos numéricos");
        }
    }

    private static void validarDataNaoNoPassado(LocalDateTime dataAgendamento) {
        if (dataAgendamento == null) {
            throw new IllegalArgumentException("dataAgendamento é obrigatória");
        }
        if (dataAgendamento.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("dataAgendamento não pode estar no passado");
        }
    }
}
