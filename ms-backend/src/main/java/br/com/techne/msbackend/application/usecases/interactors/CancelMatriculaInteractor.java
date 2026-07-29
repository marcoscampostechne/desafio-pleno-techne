package br.com.techne.msbackend.application.usecases.interactors;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import br.com.techne.msbackend.application.ports.MatriculaPort;
import br.com.techne.msbackend.application.ports.TurmaPort;
import br.com.techne.msbackend.application.usecases.CancelMatriculaUseCase;
import br.com.techne.msbackend.domain.model.Matricula;
import br.com.techne.msbackend.domain.model.StatusMatricula;
import br.com.techne.msbackend.domain.model.Turma;

@Component
public class CancelMatriculaInteractor implements CancelMatriculaUseCase {

    private final MatriculaPort matriculaPort;
    private final TurmaPort turmaPort;

    public CancelMatriculaInteractor(final MatriculaPort matriculaPort, final TurmaPort turmaPort) {
        this.matriculaPort = matriculaPort;
        this.turmaPort = turmaPort;
    }

    @Override
    @Transactional
    public Matricula execute(final Long id) {
        final Matricula matricula = matriculaPort.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("Matrícula não encontrada para o id: " + id));

        final StatusMatricula statusAtual = StatusMatricula.from(matricula.getStatus());
        if (statusAtual == StatusMatricula.CANCELADA) {
            throw new IllegalStateException("Matrícula já está cancelada");
        }

        if (statusAtual == StatusMatricula.PENDENTE || statusAtual == StatusMatricula.CONFIRMADA) {
            final Turma turma = turmaPort.buscarPorId(matricula.getIdTurma())
                    .orElseThrow(() -> new IllegalStateException(
                            "Turma não encontrada para a matrícula: " + id));
            turma.setVagas(turma.getVagas() == null ? 1 : turma.getVagas() + 1);
            turmaPort.salvar(turma);
        }

        matricula.setStatus(StatusMatricula.CANCELADA.name());
        return matriculaPort.salvar(matricula);
    }
}
