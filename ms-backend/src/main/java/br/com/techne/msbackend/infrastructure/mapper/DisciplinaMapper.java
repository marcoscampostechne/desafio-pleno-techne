package br.com.techne.msbackend.infrastructure.mapper;

import org.springframework.stereotype.Component;

import br.com.techne.msbackend.domain.model.Disciplina;
import br.com.techne.msbackend.infrastructure.controller.dto.CreateDisciplinaRequest;
import br.com.techne.msbackend.infrastructure.controller.dto.CreateDisciplinaResponse;
import br.com.techne.msbackend.infrastructure.controller.dto.GetDisciplinaResponse;
import br.com.techne.msbackend.infrastructure.controller.dto.UpdateDisciplinaRequest;
import br.com.techne.msbackend.infrastructure.persistence.entity.DisciplinaEntity;

@Component
public class DisciplinaMapper {

    public Disciplina toDomain(final DisciplinaEntity entity) {
        final Disciplina domain = new Disciplina();
        domain.setId(entity.getId());
        domain.setIdCurso(entity.getIdCurso());
        domain.setCodigo(entity.getCodigo());
        domain.setNome(entity.getNome());
        domain.setCargaHoraria(entity.getCargaHoraria());
        domain.setPeriodo(entity.getPeriodo());
        domain.setAtivo(entity.getAtivo());
        return domain;
    }

    public Disciplina toDomain(final CreateDisciplinaRequest request) {
        final Disciplina disciplina = new Disciplina();
        disciplina.setCodigoCurso(request.getCodigoCurso());
        disciplina.setCodigo(request.getCodigo());
        disciplina.setNome(request.getNome());
        disciplina.setCargaHoraria(request.getCargaHoraria());
        disciplina.setPeriodo(request.getPeriodo());
        return disciplina;
    }

    public Disciplina toDomain(final UpdateDisciplinaRequest request) {
        final Disciplina disciplina = new Disciplina();
        disciplina.setNome(request.getNome());
        disciplina.setCargaHoraria(request.getCargaHoraria());
        disciplina.setPeriodo(request.getPeriodo());
        disciplina.setAtivo(request.getAtivo());
        return disciplina;
    }

    public DisciplinaEntity toEntity(final Disciplina domain) {
        final DisciplinaEntity entity = new DisciplinaEntity();
        entity.setId(domain.getId());
        entity.setIdCurso(domain.getIdCurso());
        entity.setCodigo(domain.getCodigo());
        entity.setNome(domain.getNome());
        entity.setCargaHoraria(domain.getCargaHoraria());
        entity.setPeriodo(domain.getPeriodo());
        entity.setAtivo(domain.getAtivo() != null ? domain.getAtivo() : Boolean.TRUE);
        return entity;
    }

    public void updateEntity(final DisciplinaEntity entity, final Disciplina domain) {
        entity.setNome(domain.getNome());
        entity.setCargaHoraria(domain.getCargaHoraria());
        entity.setPeriodo(domain.getPeriodo());
        if (domain.getAtivo() != null) {
            entity.setAtivo(domain.getAtivo());
        }
    }

    public GetDisciplinaResponse toResponse(final Disciplina domain) {
        return new GetDisciplinaResponse(
                domain.getCodigo(),
                domain.getCodigoCurso(),
                domain.getNome(),
                domain.getCargaHoraria(),
                domain.getPeriodo(),
                domain.getAtivo());
    }

    public CreateDisciplinaResponse toCreateResponse(final Disciplina domain) {
        return new CreateDisciplinaResponse(domain.getCodigo(), domain.getNome(), domain.getCodigoCurso());
    }
}
