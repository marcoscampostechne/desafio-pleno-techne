package br.com.techne.msbackend.infrastructure.adapters;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import br.com.techne.msbackend.application.model.PageResult;
import br.com.techne.msbackend.application.ports.AlunoPort;
import br.com.techne.msbackend.application.ports.CursoPort;
import br.com.techne.msbackend.application.ports.MatriculaPort;
import br.com.techne.msbackend.application.ports.TurmaPort;
import br.com.techne.msbackend.application.ports.UnidadeEnsinoPort;
import br.com.techne.msbackend.domain.model.Matricula;
import br.com.techne.msbackend.infrastructure.mapper.MatriculaMapper;
import br.com.techne.msbackend.infrastructure.persistence.entity.MatriculaEntity;
import br.com.techne.msbackend.infrastructure.persistence.repository.MatriculaJpaRepository;

@Component
public class MatriculaJpaAdapter implements MatriculaPort {

    private final MatriculaJpaRepository repository;
    private final MatriculaMapper mapper;
    private final AlunoPort alunoPort;
    private final UnidadeEnsinoPort unidadeEnsinoPort;
    private final CursoPort cursoPort;
    private final TurmaPort turmaPort;

    public MatriculaJpaAdapter(
            final MatriculaJpaRepository repository,
            final MatriculaMapper mapper,
            final AlunoPort alunoPort,
            final UnidadeEnsinoPort unidadeEnsinoPort,
            final CursoPort cursoPort,
            final TurmaPort turmaPort) {
        this.repository = repository;
        this.mapper = mapper;
        this.alunoPort = alunoPort;
        this.unidadeEnsinoPort = unidadeEnsinoPort;
        this.cursoPort = cursoPort;
        this.turmaPort = turmaPort;
    }

    @Override
    public Matricula salvar(final Matricula matricula) {
        if (matricula.getId() != null) {
            final MatriculaEntity existing = repository.findById(matricula.getId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Matrícula não encontrada para o id: " + matricula.getId()));
            mapper.updateEntity(existing, matricula);
            return enrich(mapper.toDomain(repository.save(existing)));
        }
        return enrich(mapper.toDomain(repository.save(mapper.toEntity(matricula))));
    }

    @Override
    public Optional<Matricula> buscarPorId(final Long id) {
        return repository.findById(id).map(mapper::toDomain).map(this::enrich);
    }

    @Override
    public PageResult<Matricula> listarPorIdAluno(final Long idAluno, final int page, final int size) {
        final Page<MatriculaEntity> result = repository.findByIdAluno(idAluno, PageRequest.of(page, size));
        return new PageResult<>(
                result.getContent().stream().map(mapper::toDomain).map(this::enrich).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements());
    }

    @Override
    public PageResult<Matricula> listarPorIdTurma(final Long idTurma, final int page, final int size) {
        final Page<MatriculaEntity> result = repository.findByIdTurma(idTurma, PageRequest.of(page, size));
        return new PageResult<>(
                result.getContent().stream().map(mapper::toDomain).map(this::enrich).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements());
    }

    @Override
    public PageResult<Matricula> listarTodas(final int page, final int size) {
        final Page<MatriculaEntity> result =
                repository.findAllByOrderByDataMatriculaDesc(PageRequest.of(page, size));
        return new PageResult<>(
                result.getContent().stream().map(mapper::toDomain).map(this::enrich).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements());
    }

    @Override
    public boolean existePorAlunoETurma(final Long idAluno, final Long idTurma) {
        return repository.existsByIdAlunoAndIdTurma(idAluno, idTurma);
    }

    private Matricula enrich(final Matricula matricula) {
        if (matricula.getIdAluno() != null) {
            alunoPort.buscarPorId(matricula.getIdAluno())
                    .ifPresent(aluno -> matricula.setRegistroAcademico(aluno.getRegistroAcademico()));
        }
        if (matricula.getIdUnidadeEnsino() != null) {
            unidadeEnsinoPort.buscarPorId(matricula.getIdUnidadeEnsino())
                    .ifPresent(unidade -> matricula.setCodigoUnidade(unidade.getCodigo()));
        }
        if (matricula.getIdCurso() != null) {
            cursoPort.buscarPorId(matricula.getIdCurso())
                    .ifPresent(curso -> matricula.setCodigoCurso(curso.getCodigo()));
        }
        if (matricula.getIdTurma() != null) {
            turmaPort.buscarPorId(matricula.getIdTurma())
                    .ifPresent(turma -> matricula.setCodigoTurma(turma.getCodigo()));
        }
        return matricula;
    }
}
