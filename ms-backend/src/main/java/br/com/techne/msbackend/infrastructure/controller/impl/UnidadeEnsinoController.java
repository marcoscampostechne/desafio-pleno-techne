package br.com.techne.msbackend.infrastructure.controller.impl;

import java.util.List;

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
            final UnidadeEnsino criada = createUnidadeEnsinoUseCase.execute(toDomain(request));
            return ResponseEntity.status(HttpStatus.CREATED).body(unidadeEnsinoMapper.toCreateResponse(criada));
        } catch (final IllegalStateException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
        }
    }

    @Override
    public ResponseEntity<List<GetUnidadeEnsinoResponse>> listar() {
        final List<GetUnidadeEnsinoResponse> response = listUnidadeEnsinoUseCase.execute().stream()
                .map(unidadeEnsinoMapper::toResponse)
                .toList();
        return ResponseEntity.ok(response);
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
            final UnidadeEnsino dados = new UnidadeEnsino();
            dados.setNome(request.getNome());
            dados.setCnpj(request.getCnpj());
            dados.setEmail(request.getEmail());
            dados.setTelefone(request.getTelefone());
            dados.setEndereco(request.getEndereco());
            dados.setCidade(request.getCidade());
            dados.setUf(request.getUf());
            dados.setCep(request.getCep());
            dados.setAtivo(request.getAtivo());
            return ResponseEntity.ok(unidadeEnsinoMapper.toResponse(updateUnidadeEnsinoUseCase.execute(codigo, dados)));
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

    private static UnidadeEnsino toDomain(final CreateUnidadeEnsinoRequest request) {
        final UnidadeEnsino domain = new UnidadeEnsino();
        domain.setCodigo(request.getCodigo());
        domain.setNome(request.getNome());
        domain.setCnpj(request.getCnpj());
        domain.setEmail(request.getEmail());
        domain.setTelefone(request.getTelefone());
        domain.setEndereco(request.getEndereco());
        domain.setCidade(request.getCidade());
        domain.setUf(request.getUf());
        domain.setCep(request.getCep());
        return domain;
    }
}
