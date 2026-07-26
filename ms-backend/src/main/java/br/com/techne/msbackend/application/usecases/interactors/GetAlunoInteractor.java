package br.com.techne.msbackend.application.usecases.interactors;

import org.springframework.stereotype.Component;

import br.com.techne.msbackend.application.ports.AlunoPort;
import br.com.techne.msbackend.application.usecases.GetAlunoUseCase;
import br.com.techne.msbackend.domain.model.Aluno;

@Component
public class GetAlunoInteractor implements GetAlunoUseCase {

    private final AlunoPort alunoPort;

    public GetAlunoInteractor(final AlunoPort alunoPort) {
        this.alunoPort = alunoPort;
    }

    @Override
    public Aluno execute(final String registroAcademico) {
        return alunoPort.buscarPorRegistroAcademico(registroAcademico)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Aluno não encontrado para o registro acadêmico: " + registroAcademico));
    }
}
