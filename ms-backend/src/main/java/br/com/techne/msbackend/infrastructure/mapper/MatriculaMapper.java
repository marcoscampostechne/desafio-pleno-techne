package br.com.techne.msbackend.infrastructure.mapper;

import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

import br.com.techne.msbackend.domain.model.Matricula;
import br.com.techne.msbackend.infrastructure.controller.dto.CreateMatriculaRequest;
import br.com.techne.msbackend.infrastructure.controller.dto.CreateMatriculaResponse;
import br.com.techne.msbackend.infrastructure.controller.dto.GetMatriculaResponse;
import br.com.techne.msbackend.infrastructure.persistence.entity.MatriculaEntity;

@Component
public class MatriculaMapper {

    public Matricula toDomain(final MatriculaEntity entity) {
        final Matricula domain = new Matricula();
        domain.setId(entity.getId());
        domain.setIdAluno(entity.getIdAluno());
        domain.setIdUnidadeEnsino(entity.getIdUnidadeEnsino());
        domain.setIdCurso(entity.getIdCurso());
        domain.setIdTurma(entity.getIdTurma());
        domain.setStatus(entity.getStatus());
        domain.setDataMatricula(entity.getDataMatricula());
        return domain;
    }

    public Matricula toDomain(final CreateMatriculaRequest request) {
        final Matricula matricula = new Matricula();
        matricula.setRegistroAcademico(request.getRegistroAcademico());
        matricula.setCodigoUnidade(request.getCodigoUnidade());
        matricula.setCodigoCurso(request.getCodigoCurso());
        matricula.setCodigoTurma(request.getCodigoTurma());
        return matricula;
    }

    public MatriculaEntity toEntity(final Matricula domain) {
        final MatriculaEntity entity = new MatriculaEntity();
        entity.setId(domain.getId());
        entity.setIdAluno(domain.getIdAluno());
        entity.setIdUnidadeEnsino(domain.getIdUnidadeEnsino());
        entity.setIdCurso(domain.getIdCurso());
        entity.setIdTurma(domain.getIdTurma());
        entity.setStatus(domain.getStatus());
        entity.setDataMatricula(
                domain.getDataMatricula() != null ? domain.getDataMatricula() : LocalDateTime.now());
        return entity;
    }

    public void updateEntity(final MatriculaEntity entity, final Matricula domain) {
        entity.setStatus(domain.getStatus());
    }

    public GetMatriculaResponse toResponse(final Matricula domain) {
        return new GetMatriculaResponse(
                domain.getId(),
                domain.getRegistroAcademico(),
                domain.getCodigoUnidade(),
                domain.getCodigoCurso(),
                domain.getCodigoTurma(),
                domain.getStatus(),
                domain.getDataMatricula());
    }

    public CreateMatriculaResponse toCreateResponse(final Matricula domain) {
        return new CreateMatriculaResponse(
                domain.getId(),
                domain.getRegistroAcademico(),
                domain.getCodigoTurma(),
                domain.getStatus());
    }
}
