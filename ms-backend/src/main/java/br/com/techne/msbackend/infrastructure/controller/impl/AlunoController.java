package br.com.techne.msbackend.infrastructure.controller.impl;

import br.com.techne.msbackend.application.usecases.GetAlunoUseCase;
import br.com.techne.msbackend.domain.model.Aluno;
import br.com.techne.msbackend.infrastructure.controller.contracts.AlunoControllerApi;
import br.com.techne.msbackend.infrastructure.controller.dto.CreateAlunoRequest;
import br.com.techne.msbackend.infrastructure.controller.dto.CreateAlunoResponse;
import br.com.techne.msbackend.infrastructure.controller.dto.GetAlunoResponse;
import br.com.techne.msbackend.infrastructure.mapper.AlunoMapper;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class AlunoController implements AlunoControllerApi {

    private final GetAlunoUseCase getAlunoUseCase;
    private final AlunoMapper alunoMapper;

    public AlunoController(final GetAlunoUseCase getAlunoUseCase, final AlunoMapper alunoMapper) {
        this.getAlunoUseCase = getAlunoUseCase;
        this.alunoMapper = alunoMapper;
    }

    @Override
    public ResponseEntity<CreateAlunoResponse> criarAluno(final CreateAlunoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(new CreateAlunoResponse());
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
}
