package br.com.techne.msbackend.infrastructure.controller.impl;

import br.com.techne.msbackend.application.model.PageResult;
import br.com.techne.msbackend.application.usecases.CreateCursoUseCase;
import br.com.techne.msbackend.application.usecases.DeleteCursoUseCase;
import br.com.techne.msbackend.application.usecases.GetCursoUseCase;
import br.com.techne.msbackend.application.usecases.ListCursoUseCase;
import br.com.techne.msbackend.application.usecases.UpdateCursoUseCase;
import br.com.techne.msbackend.domain.model.Curso;
import br.com.techne.msbackend.infrastructure.controller.contracts.CursoControllerApi;
import br.com.techne.msbackend.infrastructure.controller.dto.CreateCursoRequest;
import br.com.techne.msbackend.infrastructure.controller.dto.CreateCursoResponse;
import br.com.techne.msbackend.infrastructure.controller.dto.GetCursoResponse;
import br.com.techne.msbackend.infrastructure.controller.dto.PagedResponse;
import br.com.techne.msbackend.infrastructure.controller.dto.UpdateCursoRequest;
import br.com.techne.msbackend.infrastructure.mapper.CursoMapper;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class CursoController implements CursoControllerApi {

    private final CreateCursoUseCase createCursoUseCase;
    private final GetCursoUseCase getCursoUseCase;
    private final ListCursoUseCase listCursoUseCase;
    private final UpdateCursoUseCase updateCursoUseCase;
    private final DeleteCursoUseCase deleteCursoUseCase;
    private final CursoMapper cursoMapper;

    public CursoController(
            final CreateCursoUseCase createCursoUseCase,
            final GetCursoUseCase getCursoUseCase,
            final ListCursoUseCase listCursoUseCase,
            final UpdateCursoUseCase updateCursoUseCase,
            final DeleteCursoUseCase deleteCursoUseCase,
            final CursoMapper cursoMapper) {
        this.createCursoUseCase = createCursoUseCase;
        this.getCursoUseCase = getCursoUseCase;
        this.listCursoUseCase = listCursoUseCase;
        this.updateCursoUseCase = updateCursoUseCase;
        this.deleteCursoUseCase = deleteCursoUseCase;
        this.cursoMapper = cursoMapper;
    }

    @Override
    public ResponseEntity<CreateCursoResponse> criar(final CreateCursoRequest request) {
        try {
            final Curso criado = createCursoUseCase.execute(cursoMapper.toDomain(request));
            return ResponseEntity.status(HttpStatus.CREATED).body(cursoMapper.toCreateResponse(criado));
        } catch (final IllegalStateException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
        }
    }

    @Override
    public ResponseEntity<PagedResponse<GetCursoResponse>> listar(final int page, final int size) {
        final PageResult<Curso> result = listCursoUseCase.execute(page, size);
        return ResponseEntity.ok(PagedResponse.of(
                result.content().stream().map(cursoMapper::toResponse).toList(),
                result.page(),
                result.size(),
                result.totalElements(),
                result.totalPages()));
    }

    @Override
    public ResponseEntity<GetCursoResponse> buscar(final String codigo) {
        try {
            return ResponseEntity.ok(cursoMapper.toResponse(getCursoUseCase.execute(codigo)));
        } catch (final IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage());
        }
    }

    @Override
    public ResponseEntity<GetCursoResponse> atualizar(final String codigo, final UpdateCursoRequest request) {
        try {
            return ResponseEntity.ok(cursoMapper.toResponse(
                    updateCursoUseCase.execute(codigo, cursoMapper.toDomain(request))));
        } catch (final IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage());
        } catch (final IllegalStateException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
        }
    }

    @Override
    public ResponseEntity<Void> excluir(final String codigo) {
        try {
            deleteCursoUseCase.execute(codigo);
            return ResponseEntity.noContent().build();
        } catch (final IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage());
        }
    }
}
