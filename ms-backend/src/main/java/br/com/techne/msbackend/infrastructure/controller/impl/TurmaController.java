package br.com.techne.msbackend.infrastructure.controller.impl;

import java.util.List;

import br.com.techne.msbackend.application.usecases.CreateTurmaUseCase;
import br.com.techne.msbackend.application.usecases.DeleteTurmaUseCase;
import br.com.techne.msbackend.application.usecases.GetTurmaUseCase;
import br.com.techne.msbackend.application.usecases.ListTurmaUseCase;
import br.com.techne.msbackend.application.usecases.UpdateTurmaUseCase;
import br.com.techne.msbackend.domain.model.Turma;
import br.com.techne.msbackend.infrastructure.controller.contracts.TurmaControllerApi;
import br.com.techne.msbackend.infrastructure.controller.dto.CreateTurmaRequest;
import br.com.techne.msbackend.infrastructure.controller.dto.CreateTurmaResponse;
import br.com.techne.msbackend.infrastructure.controller.dto.GetTurmaResponse;
import br.com.techne.msbackend.infrastructure.controller.dto.UpdateTurmaRequest;
import br.com.techne.msbackend.infrastructure.mapper.TurmaMapper;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class TurmaController implements TurmaControllerApi {

    private final CreateTurmaUseCase createTurmaUseCase;
    private final GetTurmaUseCase getTurmaUseCase;
    private final ListTurmaUseCase listTurmaUseCase;
    private final UpdateTurmaUseCase updateTurmaUseCase;
    private final DeleteTurmaUseCase deleteTurmaUseCase;
    private final TurmaMapper turmaMapper;

    public TurmaController(
            final CreateTurmaUseCase createTurmaUseCase,
            final GetTurmaUseCase getTurmaUseCase,
            final ListTurmaUseCase listTurmaUseCase,
            final UpdateTurmaUseCase updateTurmaUseCase,
            final DeleteTurmaUseCase deleteTurmaUseCase,
            final TurmaMapper turmaMapper) {
        this.createTurmaUseCase = createTurmaUseCase;
        this.getTurmaUseCase = getTurmaUseCase;
        this.listTurmaUseCase = listTurmaUseCase;
        this.updateTurmaUseCase = updateTurmaUseCase;
        this.deleteTurmaUseCase = deleteTurmaUseCase;
        this.turmaMapper = turmaMapper;
    }

    @Override
    public ResponseEntity<CreateTurmaResponse> criar(final CreateTurmaRequest request) {
        try {
            final Turma criada = createTurmaUseCase.execute(toDomain(request));
            return ResponseEntity.status(HttpStatus.CREATED).body(turmaMapper.toCreateResponse(criada));
        } catch (final IllegalStateException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
        }
    }

    @Override
    public ResponseEntity<List<GetTurmaResponse>> listar() {
        return ResponseEntity.ok(listTurmaUseCase.execute().stream().map(turmaMapper::toResponse).toList());
    }

    @Override
    public ResponseEntity<GetTurmaResponse> buscar(final String codigo) {
        try {
            return ResponseEntity.ok(turmaMapper.toResponse(getTurmaUseCase.execute(codigo)));
        } catch (final IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage());
        }
    }

    @Override
    public ResponseEntity<GetTurmaResponse> atualizar(final String codigo, final UpdateTurmaRequest request) {
        try {
            final Turma dados = new Turma();
            dados.setCodigoCurso(request.getCodigoCurso());
            dados.setNome(request.getNome());
            dados.setAnoLetivo(request.getAnoLetivo());
            dados.setSemestre(request.getSemestre());
            dados.setTurno(request.getTurno());
            dados.setVagas(request.getVagas());
            dados.setDataInicio(request.getDataInicio());
            dados.setDataFim(request.getDataFim());
            dados.setAtivo(request.getAtivo());
            return ResponseEntity.ok(turmaMapper.toResponse(updateTurmaUseCase.execute(codigo, dados)));
        } catch (final IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage());
        } catch (final IllegalStateException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
        }
    }

    @Override
    public ResponseEntity<Void> excluir(final String codigo) {
        try {
            deleteTurmaUseCase.execute(codigo);
            return ResponseEntity.noContent().build();
        } catch (final IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage());
        }
    }

    private static Turma toDomain(final CreateTurmaRequest request) {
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
}
