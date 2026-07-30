package br.com.techne.msbackend.application.usecases.interactors;

import org.springframework.stereotype.Component;

import br.com.techne.msbackend.application.model.PageResult;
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
    public PageResult<Matricula> execute(final String codigoTurma, final int page, final int size) {
        final Turma turma = turmaPort.buscarPorCodigo(codigoTurma)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Turma não encontrada para o código: " + codigoTurma));
        return matriculaPort.listarPorIdTurma(turma.getId(), page, size);
    }
}
