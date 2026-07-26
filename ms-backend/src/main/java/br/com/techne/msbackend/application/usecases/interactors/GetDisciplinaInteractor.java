package br.com.techne.msbackend.application.usecases.interactors;

import org.springframework.stereotype.Component;

import br.com.techne.msbackend.application.ports.CursoPort;
import br.com.techne.msbackend.application.ports.DisciplinaPort;
import br.com.techne.msbackend.application.usecases.GetDisciplinaUseCase;
import br.com.techne.msbackend.domain.model.Curso;
import br.com.techne.msbackend.domain.model.Disciplina;

@Component
public class GetDisciplinaInteractor implements GetDisciplinaUseCase {

    private final DisciplinaPort disciplinaPort;
    private final CursoPort cursoPort;

    public GetDisciplinaInteractor(final DisciplinaPort disciplinaPort, final CursoPort cursoPort) {
        this.disciplinaPort = disciplinaPort;
        this.cursoPort = cursoPort;
    }

    @Override
    public Disciplina execute(final String codigoCurso, final String codigoDisciplina) {
        final Curso curso = cursoPort.buscarPorCodigo(codigoCurso)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Curso não encontrado para o código: " + codigoCurso));
        return disciplinaPort.buscarPorCursoECodigo(curso.getId(), codigoDisciplina)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Disciplina não encontrada para o código " + codigoDisciplina
                                + " no curso " + codigoCurso));
    }
}
