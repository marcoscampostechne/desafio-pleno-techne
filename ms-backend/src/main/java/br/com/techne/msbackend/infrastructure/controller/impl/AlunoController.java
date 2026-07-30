package br.com.techne.msbackend.infrastructure.controller.impl;

import br.com.techne.msbackend.application.model.PageResult;
import br.com.techne.msbackend.application.usecases.CreateAlunoUseCase;
import br.com.techne.msbackend.application.usecases.DeleteAlunoUseCase;
import br.com.techne.msbackend.application.usecases.GetAlunoUseCase;
import br.com.techne.msbackend.application.usecases.ListAlunoUseCase;
import br.com.techne.msbackend.application.usecases.UpdateAlunoUseCase;
import br.com.techne.msbackend.domain.model.Aluno;
import br.com.techne.msbackend.infrastructure.controller.contracts.AlunoControllerApi;
import br.com.techne.msbackend.infrastructure.controller.dto.CreateAlunoRequest;
import br.com.techne.msbackend.infrastructure.controller.dto.CreateAlunoResponse;
import br.com.techne.msbackend.infrastructure.controller.dto.GetAlunoResponse;
import br.com.techne.msbackend.infrastructure.controller.dto.PagedResponse;
import br.com.techne.msbackend.infrastructure.controller.dto.UpdateAlunoRequest;
import br.com.techne.msbackend.infrastructure.mapper.AlunoMapper;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class AlunoController implements AlunoControllerApi {

    private final CreateAlunoUseCase createAlunoUseCase;
    private final GetAlunoUseCase getAlunoUseCase;
    private final ListAlunoUseCase listAlunoUseCase;
    private final UpdateAlunoUseCase updateAlunoUseCase;
    private final DeleteAlunoUseCase deleteAlunoUseCase;
    private final AlunoMapper alunoMapper;

    public AlunoController(
            final CreateAlunoUseCase createAlunoUseCase,
            final GetAlunoUseCase getAlunoUseCase,
            final ListAlunoUseCase listAlunoUseCase,
            final UpdateAlunoUseCase updateAlunoUseCase,
            final DeleteAlunoUseCase deleteAlunoUseCase,
            final AlunoMapper alunoMapper) {
        this.createAlunoUseCase = createAlunoUseCase;
        this.getAlunoUseCase = getAlunoUseCase;
        this.listAlunoUseCase = listAlunoUseCase;
        this.updateAlunoUseCase = updateAlunoUseCase;
        this.deleteAlunoUseCase = deleteAlunoUseCase;
        this.alunoMapper = alunoMapper;
    }

    @Override
    public ResponseEntity<CreateAlunoResponse> criarAluno(final CreateAlunoRequest request) {
        try {
            final Aluno criado = createAlunoUseCase.execute(alunoMapper.toDomain(request));
            return ResponseEntity.status(HttpStatus.CREATED).body(alunoMapper.toCreateResponse(criado));
        } catch (final IllegalStateException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
        }
    }

    @Override
    public ResponseEntity<PagedResponse<GetAlunoResponse>> listar(final int page, final int size) {
        final PageResult<Aluno> result = listAlunoUseCase.execute(page, size);
        return ResponseEntity.ok(PagedResponse.of(
                result.content().stream().map(alunoMapper::toResponse).toList(),
                result.page(),
                result.size(),
                result.totalElements(),
                result.totalPages()));
    }

    @Override
    public ResponseEntity<GetAlunoResponse> buscarAlunoPorRegistroAcademico(final String regAcademico) {
        try {
            final Aluno aluno = getAlunoUseCase.execute(regAcademico);
            return ResponseEntity.ok(alunoMapper.toResponse(aluno));
        } catch (final IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage());
        }
    }

    @Override
    public ResponseEntity<GetAlunoResponse> atualizar(final String regAcademico, final UpdateAlunoRequest request) {
        try {
            return ResponseEntity.ok(alunoMapper.toResponse(
                    updateAlunoUseCase.execute(regAcademico, alunoMapper.toDomain(request))));
        } catch (final IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage());
        } catch (final IllegalStateException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
        }
    }

    @Override
    public ResponseEntity<Void> excluir(final String regAcademico) {
        try {
            deleteAlunoUseCase.execute(regAcademico);
            return ResponseEntity.noContent().build();
        } catch (final IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage());
        }
    }
}
