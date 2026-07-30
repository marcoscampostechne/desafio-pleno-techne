package br.com.techne.msbackend.application.usecases.interactors;

import org.springframework.stereotype.Component;

import br.com.techne.msbackend.application.model.PageResult;
import br.com.techne.msbackend.application.ports.MatriculaPort;
import br.com.techne.msbackend.application.usecases.ListMatriculaUseCase;
import br.com.techne.msbackend.domain.model.Matricula;

@Component
public class ListMatriculaInteractor implements ListMatriculaUseCase {

    private final MatriculaPort matriculaPort;

    public ListMatriculaInteractor(final MatriculaPort matriculaPort) {
        this.matriculaPort = matriculaPort;
    }

    @Override
    public PageResult<Matricula> execute(final int page, final int size) {
        return matriculaPort.listarTodas(page, size);
    }
}
