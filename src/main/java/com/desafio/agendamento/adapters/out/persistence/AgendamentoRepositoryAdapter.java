package com.desafio.agendamento.adapters.out.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.desafio.agendamento.entities.Agendamento;
import com.desafio.agendamento.entities.StatusAgendamento;
import com.desafio.agendamento.usecases.ports.out.AgendamentoRepositoryPort;

@Repository
public class AgendamentoRepositoryAdapter implements AgendamentoRepositoryPort {

    private final SpringDataAgendamentoRepository repository;
    private final AgendamentoPersistenceMapper mapper;

    public AgendamentoRepositoryAdapter(
            SpringDataAgendamentoRepository repository,
            AgendamentoPersistenceMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Agendamento salvar(Agendamento agendamento) {
        AgendamentoJpaEntity entity = mapper.toJpaEntity(agendamento);
        AgendamentoJpaEntity salvo = repository.save(entity);
        return mapper.toDomain(salvo);
    }

    @Override
    public Optional<Agendamento> buscarPorId(UUID id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Agendamento> listarTodos() {
        return repository.findAll().stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Agendamento> listarPorStatus(StatusAgendamento status) {
        return repository.findByStatus(status).stream()
                .map(mapper::toDomain)
                .toList();
    }
}
