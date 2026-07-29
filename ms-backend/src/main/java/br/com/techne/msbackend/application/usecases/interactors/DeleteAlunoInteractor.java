package br.com.techne.msbackend.application.usecases.interactors;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import br.com.techne.msbackend.application.ports.AlunoPort;
import br.com.techne.msbackend.application.usecases.DeleteAlunoUseCase;
import br.com.techne.msbackend.domain.model.Aluno;

@Component
public class DeleteAlunoInteractor implements DeleteAlunoUseCase {

    private final AlunoPort alunoPort;

    public DeleteAlunoInteractor(final AlunoPort alunoPort) {
        this.alunoPort = alunoPort;
    }

    @Override
    @Transactional
    public void execute(final String registroAcademico) {
        final Aluno existente = alunoPort.buscarPorRegistroAcademico(registroAcademico)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Aluno não encontrado para o registro acadêmico: " + registroAcademico));
        existente.setAtivo(Boolean.FALSE);
        alunoPort.salvar(existente);
    }
}
