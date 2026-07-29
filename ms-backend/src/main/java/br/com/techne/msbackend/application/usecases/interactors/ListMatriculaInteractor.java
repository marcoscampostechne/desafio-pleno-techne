package br.com.techne.msbackend.application.usecases.interactors;

import java.util.List;

import org.springframework.stereotype.Component;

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
    public List<Matricula> execute() {
        return matriculaPort.listarTodas();
    }
}
