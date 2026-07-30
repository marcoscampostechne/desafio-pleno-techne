package br.com.techne.msbackend.application.usecases.interactors;

import org.springframework.stereotype.Component;

import br.com.techne.msbackend.application.model.PageResult;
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
    public PageResult<Curso> execute(final int page, final int size) {
        return cursoPort.listarAtivos(page, size);
    }
}
