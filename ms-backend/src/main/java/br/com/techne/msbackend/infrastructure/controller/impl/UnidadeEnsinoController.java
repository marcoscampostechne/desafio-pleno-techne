package br.com.techne.msbackend.infrastructure.controller.impl;

import br.com.techne.msbackend.application.model.PageResult;
import br.com.techne.msbackend.application.usecases.CreateUnidadeEnsinoUseCase;
import br.com.techne.msbackend.application.usecases.DeleteUnidadeEnsinoUseCase;
import br.com.techne.msbackend.application.usecases.GetUnidadeEnsinoUseCase;
import br.com.techne.msbackend.application.usecases.ListUnidadeEnsinoUseCase;
import br.com.techne.msbackend.application.usecases.UpdateUnidadeEnsinoUseCase;
import br.com.techne.msbackend.domain.model.UnidadeEnsino;
import br.com.techne.msbackend.infrastructure.controller.contracts.UnidadeEnsinoControllerApi;
import br.com.techne.msbackend.infrastructure.controller.dto.CreateUnidadeEnsinoRequest;
import br.com.techne.msbackend.infrastructure.controller.dto.CreateUnidadeEnsinoResponse;
import br.com.techne.msbackend.infrastructure.controller.dto.GetUnidadeEnsinoResponse;
import br.com.techne.msbackend.infrastructure.controller.dto.PagedResponse;
import br.com.techne.msbackend.infrastructure.controller.dto.UpdateUnidadeEnsinoRequest;
import br.com.techne.msbackend.infrastructure.mapper.UnidadeEnsinoMapper;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class UnidadeEnsinoController implements UnidadeEnsinoControllerApi {

    private final CreateUnidadeEnsinoUseCase createUnidadeEnsinoUseCase;
    private final GetUnidadeEnsinoUseCase getUnidadeEnsinoUseCase;
    private final ListUnidadeEnsinoUseCase listUnidadeEnsinoUseCase;
    private final UpdateUnidadeEnsinoUseCase updateUnidadeEnsinoUseCase;
    private final DeleteUnidadeEnsinoUseCase deleteUnidadeEnsinoUseCase;
    private final UnidadeEnsinoMapper unidadeEnsinoMapper;

    public UnidadeEnsinoController(
            final CreateUnidadeEnsinoUseCase createUnidadeEnsinoUseCase,
            final GetUnidadeEnsinoUseCase getUnidadeEnsinoUseCase,
            final ListUnidadeEnsinoUseCase listUnidadeEnsinoUseCase,
            final UpdateUnidadeEnsinoUseCase updateUnidadeEnsinoUseCase,
            final DeleteUnidadeEnsinoUseCase deleteUnidadeEnsinoUseCase,
            final UnidadeEnsinoMapper unidadeEnsinoMapper) {
        this.createUnidadeEnsinoUseCase = createUnidadeEnsinoUseCase;
        this.getUnidadeEnsinoUseCase = getUnidadeEnsinoUseCase;
        this.listUnidadeEnsinoUseCase = listUnidadeEnsinoUseCase;
        this.updateUnidadeEnsinoUseCase = updateUnidadeEnsinoUseCase;
        this.deleteUnidadeEnsinoUseCase = deleteUnidadeEnsinoUseCase;
        this.unidadeEnsinoMapper = unidadeEnsinoMapper;
    }

    @Override
    public ResponseEntity<CreateUnidadeEnsinoResponse> criar(final CreateUnidadeEnsinoRequest request) {
        try {
            final UnidadeEnsino criada = createUnidadeEnsinoUseCase.execute(unidadeEnsinoMapper.toDomain(request));
            return ResponseEntity.status(HttpStatus.CREATED).body(unidadeEnsinoMapper.toCreateResponse(criada));
        } catch (final IllegalStateException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
        }
    }

    @Override
    public ResponseEntity<PagedResponse<GetUnidadeEnsinoResponse>> listar(final int page, final int size) {
        final PageResult<UnidadeEnsino> result = listUnidadeEnsinoUseCase.execute(page, size);
        return ResponseEntity.ok(PagedResponse.of(
                result.content().stream().map(unidadeEnsinoMapper::toResponse).toList(),
                result.page(),
                result.size(),
                result.totalElements(),
                result.totalPages()));
    }

    @Override
    public ResponseEntity<GetUnidadeEnsinoResponse> buscar(final String codigo) {
        try {
            return ResponseEntity.ok(unidadeEnsinoMapper.toResponse(getUnidadeEnsinoUseCase.execute(codigo)));
        } catch (final IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage());
        }
    }

    @Override
    public ResponseEntity<GetUnidadeEnsinoResponse> atualizar(
            final String codigo, final UpdateUnidadeEnsinoRequest request) {
        try {
            return ResponseEntity.ok(unidadeEnsinoMapper.toResponse(
                    updateUnidadeEnsinoUseCase.execute(codigo, unidadeEnsinoMapper.toDomain(request))));
        } catch (final IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage());
        } catch (final IllegalStateException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
        }
    }

    @Override
    public ResponseEntity<Void> excluir(final String codigo) {
        try {
            deleteUnidadeEnsinoUseCase.execute(codigo);
            return ResponseEntity.noContent().build();
        } catch (final IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage());
        }
    }
}
