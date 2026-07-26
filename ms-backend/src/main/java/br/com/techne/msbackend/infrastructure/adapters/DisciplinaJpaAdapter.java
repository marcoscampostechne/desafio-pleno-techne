package br.com.techne.msbackend.infrastructure.adapters;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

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
    public List<Disciplina> listarAtivas() {
        return repository.findByAtivoTrue().stream()
                .map(mapper::toDomain)
                .map(this::enrich)
                .toList();
    }

    @Override
    public List<Disciplina> listarAtivasPorCurso(final Long idCurso) {
        return repository.findByIdCursoAndAtivoTrue(idCurso).stream()
                .map(mapper::toDomain)
                .map(this::enrich)
                .toList();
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
