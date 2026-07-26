package br.com.techne.msbackend.infrastructure.controller.impl;

import java.util.List;

import br.com.techne.msbackend.application.usecases.CreateDisciplinaUseCase;
import br.com.techne.msbackend.application.usecases.DeleteDisciplinaUseCase;
import br.com.techne.msbackend.application.usecases.GetDisciplinaUseCase;
import br.com.techne.msbackend.application.usecases.ListDisciplinaUseCase;
import br.com.techne.msbackend.application.usecases.UpdateDisciplinaUseCase;
import br.com.techne.msbackend.domain.model.Disciplina;
import br.com.techne.msbackend.infrastructure.controller.contracts.DisciplinaControllerApi;
import br.com.techne.msbackend.infrastructure.controller.dto.CreateDisciplinaRequest;
import br.com.techne.msbackend.infrastructure.controller.dto.CreateDisciplinaResponse;
import br.com.techne.msbackend.infrastructure.controller.dto.GetDisciplinaResponse;
import br.com.techne.msbackend.infrastructure.controller.dto.UpdateDisciplinaRequest;
import br.com.techne.msbackend.infrastructure.mapper.DisciplinaMapper;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class DisciplinaController implements DisciplinaControllerApi {

    private final CreateDisciplinaUseCase createDisciplinaUseCase;
    private final GetDisciplinaUseCase getDisciplinaUseCase;
    private final ListDisciplinaUseCase listDisciplinaUseCase;
    private final UpdateDisciplinaUseCase updateDisciplinaUseCase;
    private final DeleteDisciplinaUseCase deleteDisciplinaUseCase;
    private final DisciplinaMapper disciplinaMapper;

    public DisciplinaController(
            final CreateDisciplinaUseCase createDisciplinaUseCase,
            final GetDisciplinaUseCase getDisciplinaUseCase,
            final ListDisciplinaUseCase listDisciplinaUseCase,
            final UpdateDisciplinaUseCase updateDisciplinaUseCase,
            final DeleteDisciplinaUseCase deleteDisciplinaUseCase,
            final DisciplinaMapper disciplinaMapper) {
        this.createDisciplinaUseCase = createDisciplinaUseCase;
        this.getDisciplinaUseCase = getDisciplinaUseCase;
        this.listDisciplinaUseCase = listDisciplinaUseCase;
        this.updateDisciplinaUseCase = updateDisciplinaUseCase;
        this.deleteDisciplinaUseCase = deleteDisciplinaUseCase;
        this.disciplinaMapper = disciplinaMapper;
    }

    @Override
    public ResponseEntity<CreateDisciplinaResponse> criar(final CreateDisciplinaRequest request) {
        try {
            final Disciplina criada = createDisciplinaUseCase.execute(toDomain(request));
            return ResponseEntity.status(HttpStatus.CREATED).body(disciplinaMapper.toCreateResponse(criada));
        } catch (final IllegalStateException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
        }
    }

    @Override
    public ResponseEntity<List<GetDisciplinaResponse>> listar(final String codigoCurso) {
        try {
            return ResponseEntity.ok(listDisciplinaUseCase.execute(codigoCurso).stream()
                    .map(disciplinaMapper::toResponse)
                    .toList());
        } catch (final IllegalStateException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
        }
    }

    @Override
    public ResponseEntity<GetDisciplinaResponse> buscar(final String codigoCurso, final String codigoDisciplina) {
        try {
            return ResponseEntity.ok(disciplinaMapper.toResponse(
                    getDisciplinaUseCase.execute(codigoCurso, codigoDisciplina)));
        } catch (final IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage());
        }
    }

    @Override
    public ResponseEntity<GetDisciplinaResponse> atualizar(
            final String codigoCurso,
            final String codigoDisciplina,
            final UpdateDisciplinaRequest request) {
        try {
            final Disciplina dados = new Disciplina();
            dados.setNome(request.getNome());
            dados.setCargaHoraria(request.getCargaHoraria());
            dados.setPeriodo(request.getPeriodo());
            dados.setAtivo(request.getAtivo());
            return ResponseEntity.ok(disciplinaMapper.toResponse(
                    updateDisciplinaUseCase.execute(codigoCurso, codigoDisciplina, dados)));
        } catch (final IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage());
        }
    }

    @Override
    public ResponseEntity<Void> excluir(final String codigoCurso, final String codigoDisciplina) {
        try {
            deleteDisciplinaUseCase.execute(codigoCurso, codigoDisciplina);
            return ResponseEntity.noContent().build();
        } catch (final IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage());
        }
    }

    private static Disciplina toDomain(final CreateDisciplinaRequest request) {
        final Disciplina disciplina = new Disciplina();
        disciplina.setCodigoCurso(request.getCodigoCurso());
        disciplina.setCodigo(request.getCodigo());
        disciplina.setNome(request.getNome());
        disciplina.setCargaHoraria(request.getCargaHoraria());
        disciplina.setPeriodo(request.getPeriodo());
        return disciplina;
    }
}
