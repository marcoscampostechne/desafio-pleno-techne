package br.com.techne.msbackend.infrastructure.adapters;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import br.com.techne.msbackend.application.model.PageResult;
import br.com.techne.msbackend.application.ports.CursoPort;
import br.com.techne.msbackend.application.ports.DisciplinaPort;
import br.com.techne.msbackend.domain.model.Disciplina;
import br.com.techne.msbackend.infrastructure.mapper.DisciplinaMapper;
import br.com.techne.msbackend.infrastructure.persistence.entity.DisciplinaEntity;
import br.com.techne.msbackend.infrastructure.persistence.repository.DisciplinaJpaRepository;

@Component
public class DisciplinaJpaAdapter implements DisciplinaPort {

    private final DisciplinaJpaRepository repository;
    private final DisciplinaMapper mapper;
    private final CursoPort cursoPort;

    public DisciplinaJpaAdapter(
            final DisciplinaJpaRepository repository,
            final DisciplinaMapper mapper,
            final CursoPort cursoPort) {
        this.repository = repository;
        this.mapper = mapper;
        this.cursoPort = cursoPort;
    }

    @Override
    public Disciplina salvar(final Disciplina disciplina) {
        if (disciplina.getId() != null) {
            final DisciplinaEntity existing = repository.findById(disciplina.getId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Disciplina não encontrada para o id: " + disciplina.getId()));
            mapper.updateEntity(existing, disciplina);
            return enrich(mapper.toDomain(repository.save(existing)));
        }
        return enrich(mapper.toDomain(repository.save(mapper.toEntity(disciplina))));
    }

    @Override
    public Optional<Disciplina> buscarPorCursoECodigo(final Long idCurso, final String codigo) {
        return repository.findByIdCursoAndCodigo(idCurso, codigo)
                .map(mapper::toDomain)
                .map(this::enrich);
    }

    @Override
    public PageResult<Disciplina> listarAtivas(final int page, final int size) {
        final Page<DisciplinaEntity> result = repository.findByAtivoTrue(PageRequest.of(page, size));
        return new PageResult<>(
                result.getContent().stream().map(mapper::toDomain).map(this::enrich).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements());
    }

    @Override
    public PageResult<Disciplina> listarAtivasPorCurso(final Long idCurso, final int page, final int size) {
        final Page<DisciplinaEntity> result =
                repository.findByIdCursoAndAtivoTrue(idCurso, PageRequest.of(page, size));
        return new PageResult<>(
                result.getContent().stream().map(mapper::toDomain).map(this::enrich).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements());
    }

    @Override
    public boolean existePorCursoECodigo(final Long idCurso, final String codigo) {
        return repository.existsByIdCursoAndCodigo(idCurso, codigo);
    }

    private Disciplina enrich(final Disciplina disciplina) {
        if (disciplina.getIdCurso() != null) {
            cursoPort.buscarPorId(disciplina.getIdCurso())
                    .ifPresent(curso -> disciplina.setCodigoCurso(curso.getCodigo()));
        }
        return disciplina;
    }
}
