package br.com.techne.msbackend.infrastructure.mapper;

import org.springframework.stereotype.Component;

import br.com.techne.msbackend.domain.model.Curso;
import br.com.techne.msbackend.infrastructure.controller.dto.CreateCursoRequest;
import br.com.techne.msbackend.infrastructure.controller.dto.CreateCursoResponse;
import br.com.techne.msbackend.infrastructure.controller.dto.GetCursoResponse;
import br.com.techne.msbackend.infrastructure.controller.dto.UpdateCursoRequest;
import br.com.techne.msbackend.infrastructure.persistence.entity.CursoEntity;

@Component
public class CursoMapper {

    public Curso toDomain(final CursoEntity entity) {
        final Curso domain = new Curso();
        domain.setId(entity.getId());
        domain.setIdUnidadeEnsino(entity.getIdUnidadeEnsino());
        domain.setCodigo(entity.getCodigo());
        domain.setNome(entity.getNome());
        domain.setDescricao(entity.getDescricao());
        domain.setCargaHoraria(entity.getCargaHoraria());
        domain.setModalidade(entity.getModalidade());
        domain.setAtivo(entity.getAtivo());
        return domain;
    }

    public Curso toDomain(final CreateCursoRequest request) {
        final Curso curso = new Curso();
        curso.setCodigoUnidade(request.getCodigoUnidade());
        curso.setCodigo(request.getCodigo());
        curso.setNome(request.getNome());
        curso.setDescricao(request.getDescricao());
        curso.setCargaHoraria(request.getCargaHoraria());
        curso.setModalidade(request.getModalidade());
        return curso;
    }

    public Curso toDomain(final UpdateCursoRequest request) {
        final Curso curso = new Curso();
        curso.setCodigoUnidade(request.getCodigoUnidade());
        curso.setNome(request.getNome());
        curso.setDescricao(request.getDescricao());
        curso.setCargaHoraria(request.getCargaHoraria());
        curso.setModalidade(request.getModalidade());
        curso.setAtivo(request.getAtivo());
        return curso;
    }

    public CursoEntity toEntity(final Curso domain) {
        final CursoEntity entity = new CursoEntity();
        entity.setId(domain.getId());
        entity.setIdUnidadeEnsino(domain.getIdUnidadeEnsino());
        entity.setCodigo(domain.getCodigo());
        entity.setNome(domain.getNome());
        entity.setDescricao(domain.getDescricao());
        entity.setCargaHoraria(domain.getCargaHoraria());
        entity.setModalidade(domain.getModalidade());
        entity.setAtivo(domain.getAtivo() != null ? domain.getAtivo() : Boolean.TRUE);
        return entity;
    }

    public void updateEntity(final CursoEntity entity, final Curso domain) {
        entity.setIdUnidadeEnsino(domain.getIdUnidadeEnsino());
        entity.setNome(domain.getNome());
        entity.setDescricao(domain.getDescricao());
        entity.setCargaHoraria(domain.getCargaHoraria());
        entity.setModalidade(domain.getModalidade());
        if (domain.getAtivo() != null) {
            entity.setAtivo(domain.getAtivo());
        }
    }

    public GetCursoResponse toResponse(final Curso domain) {
        return new GetCursoResponse(
                domain.getCodigo(),
                domain.getCodigoUnidade(),
                domain.getNome(),
                domain.getDescricao(),
                domain.getCargaHoraria(),
                domain.getModalidade(),
                domain.getAtivo());
    }

    public CreateCursoResponse toCreateResponse(final Curso domain) {
        return new CreateCursoResponse(domain.getCodigo(), domain.getNome());
    }
}
