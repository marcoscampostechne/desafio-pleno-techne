package br.com.techne.msbackend.application.usecases.interactors;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import br.com.techne.msbackend.application.ports.TurmaPort;
import br.com.techne.msbackend.application.usecases.DeleteTurmaUseCase;
import br.com.techne.msbackend.domain.model.Turma;

@Component
public class DeleteTurmaInteractor implements DeleteTurmaUseCase {

    private final TurmaPort turmaPort;

    public DeleteTurmaInteractor(final TurmaPort turmaPort) {
        this.turmaPort = turmaPort;
    }

    @Override
    @Transactional
    public void execute(final String codigo) {
        final Turma existente = turmaPort.buscarPorCodigo(codigo)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Turma não encontrada para o código: " + codigo));
        existente.setAtivo(Boolean.FALSE);
        turmaPort.salvar(existente);
    }
}
