package br.com.techne.msbackend.infrastructure.controller.impl;

import br.com.techne.msbackend.application.model.PageResult;
import br.com.techne.msbackend.application.usecases.CancelMatriculaUseCase;
import br.com.techne.msbackend.application.usecases.ConfirmMatriculaUseCase;
import br.com.techne.msbackend.application.usecases.CreateMatriculaUseCase;
import br.com.techne.msbackend.application.usecases.ListMatriculaByAlunoUseCase;
import br.com.techne.msbackend.application.usecases.ListMatriculaByTurmaUseCase;
import br.com.techne.msbackend.application.usecases.ListMatriculaUseCase;
import br.com.techne.msbackend.domain.model.Matricula;
import br.com.techne.msbackend.infrastructure.controller.contracts.MatriculaControllerApi;
import br.com.techne.msbackend.infrastructure.controller.dto.CreateMatriculaRequest;
import br.com.techne.msbackend.infrastructure.controller.dto.CreateMatriculaResponse;
import br.com.techne.msbackend.infrastructure.controller.dto.GetMatriculaResponse;
import br.com.techne.msbackend.infrastructure.controller.dto.PagedResponse;
import br.com.techne.msbackend.infrastructure.mapper.MatriculaMapper;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class MatriculaController implements MatriculaControllerApi {

    private final CreateMatriculaUseCase createMatriculaUseCase;
    private final ConfirmMatriculaUseCase confirmMatriculaUseCase;
    private final CancelMatriculaUseCase cancelMatriculaUseCase;
    private final ListMatriculaUseCase listMatriculaUseCase;
    private final ListMatriculaByAlunoUseCase listMatriculaByAlunoUseCase;
    private final ListMatriculaByTurmaUseCase listMatriculaByTurmaUseCase;
    private final MatriculaMapper matriculaMapper;

    public MatriculaController(
            final CreateMatriculaUseCase createMatriculaUseCase,
            final ConfirmMatriculaUseCase confirmMatriculaUseCase,
            final CancelMatriculaUseCase cancelMatriculaUseCase,
            final ListMatriculaUseCase listMatriculaUseCase,
            final ListMatriculaByAlunoUseCase listMatriculaByAlunoUseCase,
            final ListMatriculaByTurmaUseCase listMatriculaByTurmaUseCase,
            final MatriculaMapper matriculaMapper) {
        this.createMatriculaUseCase = createMatriculaUseCase;
        this.confirmMatriculaUseCase = confirmMatriculaUseCase;
        this.cancelMatriculaUseCase = cancelMatriculaUseCase;
        this.listMatriculaUseCase = listMatriculaUseCase;
        this.listMatriculaByAlunoUseCase = listMatriculaByAlunoUseCase;
        this.listMatriculaByTurmaUseCase = listMatriculaByTurmaUseCase;
        this.matriculaMapper = matriculaMapper;
    }

    @Override
    public ResponseEntity<CreateMatriculaResponse> criar(final CreateMatriculaRequest request) {
        try {
            final Matricula criada = createMatriculaUseCase.execute(matriculaMapper.toDomain(request));
            return ResponseEntity.status(HttpStatus.CREATED).body(matriculaMapper.toCreateResponse(criada));
        } catch (final IllegalStateException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
        }
    }

    @Override
    public ResponseEntity<PagedResponse<GetMatriculaResponse>> listar(final int page, final int size) {
        final PageResult<Matricula> result = listMatriculaUseCase.execute(page, size);
        return ResponseEntity.ok(PagedResponse.of(
                result.content().stream().map(matriculaMapper::toResponse).toList(),
                result.page(),
                result.size(),
                result.totalElements(),
                result.totalPages()));
    }

    @Override
    public ResponseEntity<PagedResponse<GetMatriculaResponse>> listarPorAluno(
            final String registroAcademico, final int page, final int size) {
        try {
            final PageResult<Matricula> result =
                    listMatriculaByAlunoUseCase.execute(registroAcademico, page, size);
            return ResponseEntity.ok(PagedResponse.of(
                    result.content().stream().map(matriculaMapper::toResponse).toList(),
                    result.page(),
                    result.size(),
                    result.totalElements(),
                    result.totalPages()));
        } catch (final IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage());
        }
    }

    @Override
    public ResponseEntity<PagedResponse<GetMatriculaResponse>> listarPorTurma(
            final String codigoTurma, final int page, final int size) {
        try {
            final PageResult<Matricula> result =
                    listMatriculaByTurmaUseCase.execute(codigoTurma, page, size);
            return ResponseEntity.ok(PagedResponse.of(
                    result.content().stream().map(matriculaMapper::toResponse).toList(),
                    result.page(),
                    result.size(),
                    result.totalElements(),
                    result.totalPages()));
        } catch (final IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage());
        }
    }

    @Override
    public ResponseEntity<GetMatriculaResponse> confirmar(final Long id) {
        try {
            return ResponseEntity.ok(matriculaMapper.toResponse(confirmMatriculaUseCase.execute(id)));
        } catch (final IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage());
        } catch (final IllegalStateException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
        }
    }

    @Override
    public ResponseEntity<GetMatriculaResponse> cancelar(final Long id) {
        try {
            return ResponseEntity.ok(matriculaMapper.toResponse(cancelMatriculaUseCase.execute(id)));
        } catch (final IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage());
        } catch (final IllegalStateException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
        }
    }
}
