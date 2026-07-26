package br.com.techne.msbackend.application.usecases.interactors;

import org.springframework.stereotype.Component;

import br.com.techne.msbackend.application.ports.CursoPort;
import br.com.techne.msbackend.application.usecases.GetCursoUseCase;
import br.com.techne.msbackend.domain.model.Curso;

@Component
public class GetCursoInteractor implements GetCursoUseCase {

    private final CursoPort cursoPort;

    public GetCursoInteractor(final CursoPort cursoPort) {
        this.cursoPort = cursoPort;
    }

    @Override
    public Curso execute(final String codigo) {
        return cursoPort.buscarPorCodigo(codigo)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Curso não encontrado para o código: " + codigo));
    }
}
