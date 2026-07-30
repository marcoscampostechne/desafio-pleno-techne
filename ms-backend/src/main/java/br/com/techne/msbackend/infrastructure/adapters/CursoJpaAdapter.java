package br.com.techne.msbackend.infrastructure.adapters;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import br.com.techne.msbackend.application.model.PageResult;
import br.com.techne.msbackend.application.ports.CursoPort;
import br.com.techne.msbackend.application.ports.UnidadeEnsinoPort;
import br.com.techne.msbackend.domain.model.Curso;
import br.com.techne.msbackend.infrastructure.mapper.CursoMapper;
import br.com.techne.msbackend.infrastructure.persistence.entity.CursoEntity;
import br.com.techne.msbackend.infrastructure.persistence.repository.CursoJpaRepository;

@Component
public class CursoJpaAdapter implements CursoPort {

    private final CursoJpaRepository repository;
    private final CursoMapper mapper;
    private final UnidadeEnsinoPort unidadeEnsinoPort;

    public CursoJpaAdapter(
            final CursoJpaRepository repository,
            final CursoMapper mapper,
            final UnidadeEnsinoPort unidadeEnsinoPort) {
        this.repository = repository;
        this.mapper = mapper;
        this.unidadeEnsinoPort = unidadeEnsinoPort;
    }

    @Override
    public Curso salvar(final Curso curso) {
        if (curso.getId() != null) {
            final CursoEntity existing = repository.findById(curso.getId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Curso não encontrado para o id: " + curso.getId()));
            mapper.updateEntity(existing, curso);
            return enrich(mapper.toDomain(repository.save(existing)));
        }
        return enrich(mapper.toDomain(repository.save(mapper.toEntity(curso))));
    }

    @Override
    public Optional<Curso> buscarPorId(final Long id) {
        return repository.findById(id).map(mapper::toDomain).map(this::enrich);
    }

    @Override
    public Optional<Curso> buscarPorCodigo(final String codigo) {
        return repository.findByCodigo(codigo).map(mapper::toDomain).map(this::enrich);
    }

    @Override
    public PageResult<Curso> listarAtivos(final int page, final int size) {
        final Page<CursoEntity> result = repository.findByAtivoTrue(PageRequest.of(page, size));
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

    private Curso enrich(final Curso curso) {
        if (curso.getIdUnidadeEnsino() != null) {
            unidadeEnsinoPort.buscarPorId(curso.getIdUnidadeEnsino())
                    .ifPresent(unidade -> curso.setCodigoUnidade(unidade.getCodigo()));
        }
        return curso;
    }
}
