package com.desafio.agendamento.adapters.out.persistence;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import com.desafio.agendamento.entities.Agendamento;
import com.desafio.agendamento.entities.StatusAgendamento;
import com.desafio.agendamento.entities.pagination.PaginaResultado;
import com.desafio.agendamento.entities.pagination.PaginacaoQuery;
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
    public PaginaResultado<Agendamento> listarTodos(PaginacaoQuery paginacao) {
        return toPaginaResultado(repository.findAll(toPageable(paginacao)));
    }

    @Override
    public PaginaResultado<Agendamento> listarPorStatus(StatusAgendamento status, PaginacaoQuery paginacao) {
        return toPaginaResultado(repository.findByStatus(status, toPageable(paginacao)));
    }

    private Pageable toPageable(PaginacaoQuery paginacao) {
        return PageRequest.of(
                paginacao.pagina(),
                paginacao.tamanho(),
                Sort.by(Sort.Direction.DESC, "criadoEm"));
    }

    private PaginaResultado<Agendamento> toPaginaResultado(Page<AgendamentoJpaEntity> page) {
        return new PaginaResultado<>(
                page.getContent().stream().map(mapper::toDomain).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages());
    }
}
