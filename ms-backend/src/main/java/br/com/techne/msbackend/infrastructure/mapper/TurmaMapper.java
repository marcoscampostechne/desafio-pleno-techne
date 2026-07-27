package br.com.techne.msbackend.infrastructure.mapper;

import org.springframework.stereotype.Component;

import br.com.techne.msbackend.domain.model.Turma;
import br.com.techne.msbackend.infrastructure.controller.dto.CreateTurmaRequest;
import br.com.techne.msbackend.infrastructure.controller.dto.CreateTurmaResponse;
import br.com.techne.msbackend.infrastructure.controller.dto.GetTurmaResponse;
import br.com.techne.msbackend.infrastructure.controller.dto.UpdateTurmaRequest;
import br.com.techne.msbackend.infrastructure.persistence.entity.TurmaEntity;

@Component
public class TurmaMapper {

    public Turma toDomain(final TurmaEntity entity) {
        final Turma domain = new Turma();
        domain.setId(entity.getId());
        domain.setIdCurso(entity.getIdCurso());
        domain.setCodigo(entity.getCodigo());
        domain.setNome(entity.getNome());
        domain.setAnoLetivo(entity.getAnoLetivo());
        domain.setSemestre(entity.getSemestre());
        domain.setTurno(entity.getTurno());
        domain.setVagas(entity.getVagas());
        domain.setDataInicio(entity.getDataInicio());
        domain.setDataFim(entity.getDataFim());
        domain.setAtivo(entity.getAtivo());
        return domain;
    }

    public Turma toDomain(final CreateTurmaRequest request) {
        final Turma turma = new Turma();
        turma.setCodigoCurso(request.getCodigoCurso());
        turma.setCodigo(request.getCodigo());
        turma.setNome(request.getNome());
        turma.setAnoLetivo(request.getAnoLetivo());
        turma.setSemestre(request.getSemestre());
        turma.setTurno(request.getTurno());
        turma.setVagas(request.getVagas());
        turma.setDataInicio(request.getDataInicio());
        turma.setDataFim(request.getDataFim());
        return turma;
    }

    public Turma toDomain(final UpdateTurmaRequest request) {
        final Turma turma = new Turma();
        turma.setCodigoCurso(request.getCodigoCurso());
        turma.setNome(request.getNome());
        turma.setAnoLetivo(request.getAnoLetivo());
        turma.setSemestre(request.getSemestre());
        turma.setTurno(request.getTurno());
        turma.setVagas(request.getVagas());
        turma.setDataInicio(request.getDataInicio());
        turma.setDataFim(request.getDataFim());
        turma.setAtivo(request.getAtivo());
        return turma;
    }

    public TurmaEntity toEntity(final Turma domain) {
        final TurmaEntity entity = new TurmaEntity();
        entity.setId(domain.getId());
        entity.setIdCurso(domain.getIdCurso());
        entity.setCodigo(domain.getCodigo());
        entity.setNome(domain.getNome());
        entity.setAnoLetivo(domain.getAnoLetivo());
        entity.setSemestre(domain.getSemestre());
        entity.setTurno(domain.getTurno());
        entity.setVagas(domain.getVagas());
        entity.setDataInicio(domain.getDataInicio());
        entity.setDataFim(domain.getDataFim());
        entity.setAtivo(domain.getAtivo() != null ? domain.getAtivo() : Boolean.TRUE);
        return entity;
    }

    public void updateEntity(final TurmaEntity entity, final Turma domain) {
        entity.setIdCurso(domain.getIdCurso());
        entity.setNome(domain.getNome());
        entity.setAnoLetivo(domain.getAnoLetivo());
        entity.setSemestre(domain.getSemestre());
        entity.setTurno(domain.getTurno());
        entity.setVagas(domain.getVagas());
        entity.setDataInicio(domain.getDataInicio());
        entity.setDataFim(domain.getDataFim());
        if (domain.getAtivo() != null) {
            entity.setAtivo(domain.getAtivo());
        }
    }

    public GetTurmaResponse toResponse(final Turma domain) {
        return new GetTurmaResponse(
                domain.getCodigo(),
                domain.getCodigoCurso(),
                domain.getNome(),
                domain.getAnoLetivo(),
                domain.getSemestre(),
                domain.getTurno(),
                domain.getVagas(),
                domain.getDataInicio(),
                domain.getDataFim(),
                domain.getAtivo());
    }

    public CreateTurmaResponse toCreateResponse(final Turma domain) {
        return new CreateTurmaResponse(domain.getCodigo(), domain.getNome());
    }
}
