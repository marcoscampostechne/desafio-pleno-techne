package br.com.techne.msbackend.application.usecases.interactors;

import org.springframework.stereotype.Component;

import br.com.techne.msbackend.application.ports.TurmaPort;
import br.com.techne.msbackend.application.usecases.GetTurmaUseCase;
import br.com.techne.msbackend.domain.model.Turma;

@Component
public class GetTurmaInteractor implements GetTurmaUseCase {

    private final TurmaPort turmaPort;

    public GetTurmaInteractor(final TurmaPort turmaPort) {
        this.turmaPort = turmaPort;
    }

    @Override
    public Turma execute(final String codigo) {
        return turmaPort.buscarPorCodigo(codigo)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Turma não encontrada para o código: " + codigo));
    }
}
