package br.com.techne.msbackend.application.usecases.interactors;

import org.springframework.stereotype.Component;

import br.com.techne.msbackend.application.model.PageResult;
import br.com.techne.msbackend.application.ports.AlunoPort;
import br.com.techne.msbackend.application.usecases.ListAlunoUseCase;
import br.com.techne.msbackend.domain.model.Aluno;

@Component
public class ListAlunoInteractor implements ListAlunoUseCase {

    private final AlunoPort alunoPort;

    public ListAlunoInteractor(final AlunoPort alunoPort) {
        this.alunoPort = alunoPort;
    }

    @Override
    public PageResult<Aluno> execute(final int page, final int size) {
        return alunoPort.listarAtivos(page, size);
    }
}
