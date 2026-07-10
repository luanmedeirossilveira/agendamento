package com.desafio.agendamento.adapters.out.persistence;

import org.springframework.stereotype.Component;

import com.desafio.agendamento.entities.Agendamento;

@Component
public class AgendamentoPersistenceMapper {

    public AgendamentoJpaEntity toJpaEntity(Agendamento agendamento) {
        return AgendamentoJpaEntity.builder()
                .id(agendamento.getId())
                .pacienteNome(agendamento.getPacienteNome())
                .pacienteCpf(agendamento.getPacienteCpf())
                .dataAgendamento(agendamento.getDataAgendamento())
                .status(agendamento.getStatus())
                .observacao(agendamento.getObservacao())
                .criadoEm(agendamento.getCriadoEm())
                .build();
    }

    public Agendamento toDomain(AgendamentoJpaEntity entity) {
        return Agendamento.reconstituir(
                entity.getId(),
                entity.getPacienteNome(),
                entity.getPacienteCpf(),
                entity.getDataAgendamento(),
                entity.getStatus(),
                entity.getObservacao(),
                entity.getCriadoEm());
    }
}
