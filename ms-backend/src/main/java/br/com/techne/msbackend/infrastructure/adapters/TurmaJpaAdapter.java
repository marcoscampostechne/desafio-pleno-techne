package br.com.techne.msbackend.infrastructure.adapters;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import br.com.techne.msbackend.application.model.PageResult;
import br.com.techne.msbackend.application.ports.CursoPort;
import br.com.techne.msbackend.application.ports.TurmaPort;
import br.com.techne.msbackend.domain.model.Turma;
import br.com.techne.msbackend.infrastructure.mapper.TurmaMapper;
import br.com.techne.msbackend.infrastructure.persistence.entity.TurmaEntity;
import br.com.techne.msbackend.infrastructure.persistence.repository.TurmaJpaRepository;

@Component
public class TurmaJpaAdapter implements TurmaPort {

    private final TurmaJpaRepository repository;
    private final TurmaMapper mapper;
    private final CursoPort cursoPort;

    public TurmaJpaAdapter(
            final TurmaJpaRepository repository,
            final TurmaMapper mapper,
            final CursoPort cursoPort) {
        this.repository = repository;
        this.mapper = mapper;
        this.cursoPort = cursoPort;
    }

    @Override
    public Turma salvar(final Turma turma) {
        if (turma.getId() != null) {
            final TurmaEntity existing = repository.findById(turma.getId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Turma não encontrada para o id: " + turma.getId()));
            mapper.updateEntity(existing, turma);
            return enrich(mapper.toDomain(repository.save(existing)));
        }
        return enrich(mapper.toDomain(repository.save(mapper.toEntity(turma))));
    }

    @Override
    public Optional<Turma> buscarPorId(final Long id) {
        return repository.findById(id).map(mapper::toDomain).map(this::enrich);
    }

    @Override
    public Optional<Turma> buscarPorCodigo(final String codigo) {
        return repository.findByCodigo(codigo).map(mapper::toDomain).map(this::enrich);
    }

    @Override
    public PageResult<Turma> listarAtivas(final int page, final int size) {
        final Page<TurmaEntity> result = repository.findByAtivoTrue(PageRequest.of(page, size));
        return new PageResult<>(
                result.getContent().stream().map(mapper::toDomain).map(this::enrich).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements());
    }

    @Override
    public boolean existePorCodigo(final String codigo) {
        return repository.existsByCodigo(codigo);
    }

    private Turma enrich(final Turma turma) {
        if (turma.getIdCurso() != null) {
            cursoPort.buscarPorId(turma.getIdCurso())
                    .ifPresent(curso -> turma.setCodigoCurso(curso.getCodigo()));
        }
        return turma;
    }
}
