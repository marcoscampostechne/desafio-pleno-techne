package br.com.techne.msbackend.application.usecases.interactors;

import org.springframework.stereotype.Component;

import br.com.techne.msbackend.application.model.PageResult;
import br.com.techne.msbackend.application.ports.AlunoPort;
import br.com.techne.msbackend.application.ports.MatriculaPort;
import br.com.techne.msbackend.application.usecases.ListMatriculaByAlunoUseCase;
import br.com.techne.msbackend.domain.model.Aluno;
import br.com.techne.msbackend.domain.model.Matricula;

@Component
public class ListMatriculaByAlunoInteractor implements ListMatriculaByAlunoUseCase {

    private final MatriculaPort matriculaPort;
    private final AlunoPort alunoPort;

    public ListMatriculaByAlunoInteractor(final MatriculaPort matriculaPort, final AlunoPort alunoPort) {
        this.matriculaPort = matriculaPort;
        this.alunoPort = alunoPort;
    }

    @Override
    public PageResult<Matricula> execute(final String registroAcademico, final int page, final int size) {
        final Aluno aluno = alunoPort.buscarPorRegistroAcademico(registroAcademico)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Aluno não encontrado para o registro acadêmico: " + registroAcademico));
        return matriculaPort.listarPorIdAluno(aluno.getId(), page, size);
    }
}
