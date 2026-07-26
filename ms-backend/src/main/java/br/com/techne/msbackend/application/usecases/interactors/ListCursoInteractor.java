package br.com.techne.msbackend.application.usecases.interactors;

import java.util.List;

import org.springframework.stereotype.Component;

import br.com.techne.msbackend.application.ports.CursoPort;
import br.com.techne.msbackend.application.usecases.ListCursoUseCase;
import br.com.techne.msbackend.domain.model.Curso;

@Component
public class ListCursoInteractor implements ListCursoUseCase {

    private final CursoPort cursoPort;

    public ListCursoInteractor(final CursoPort cursoPort) {
        this.cursoPort = cursoPort;
    }

    @Override
    public List<Curso> execute() {
        return cursoPort.listarAtivos();
    }
}
