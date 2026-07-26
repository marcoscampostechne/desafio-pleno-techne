package br.com.techne.msbackend.application.usecases.interactors;

import java.util.List;

import org.springframework.stereotype.Component;

import br.com.techne.msbackend.application.ports.TurmaPort;
import br.com.techne.msbackend.application.usecases.ListTurmaUseCase;
import br.com.techne.msbackend.domain.model.Turma;

@Component
public class ListTurmaInteractor implements ListTurmaUseCase {

    private final TurmaPort turmaPort;

    public ListTurmaInteractor(final TurmaPort turmaPort) {
        this.turmaPort = turmaPort;
    }

    @Override
    public List<Turma> execute() {
        return turmaPort.listarAtivas();
    }
}
