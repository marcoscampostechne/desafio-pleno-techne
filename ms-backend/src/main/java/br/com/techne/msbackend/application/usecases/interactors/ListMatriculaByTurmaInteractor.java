package br.com.techne.msbackend.application.usecases.interactors;

import java.util.List;

import org.springframework.stereotype.Component;

import br.com.techne.msbackend.application.ports.MatriculaPort;
import br.com.techne.msbackend.application.ports.TurmaPort;
import br.com.techne.msbackend.application.usecases.ListMatriculaByTurmaUseCase;
import br.com.techne.msbackend.domain.model.Matricula;
import br.com.techne.msbackend.domain.model.Turma;

@Component
public class ListMatriculaByTurmaInteractor implements ListMatriculaByTurmaUseCase {

    private final MatriculaPort matriculaPort;
    private final TurmaPort turmaPort;

    public ListMatriculaByTurmaInteractor(final MatriculaPort matriculaPort, final TurmaPort turmaPort) {
        this.matriculaPort = matriculaPort;
        this.turmaPort = turmaPort;
    }

    @Override
    public List<Matricula> execute(final String codigoTurma) {
        final Turma turma = turmaPort.buscarPorCodigo(codigoTurma)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Turma não encontrada para o código: " + codigoTurma));
        return matriculaPort.listarPorIdTurma(turma.getId());
    }
}
