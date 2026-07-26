package br.com.techne.msbackend.application.usecases.interactors;

import java.util.List;

import org.springframework.stereotype.Component;

import br.com.techne.msbackend.application.ports.CursoPort;
import br.com.techne.msbackend.application.ports.DisciplinaPort;
import br.com.techne.msbackend.application.usecases.ListDisciplinaUseCase;
import br.com.techne.msbackend.domain.model.Curso;
import br.com.techne.msbackend.domain.model.Disciplina;

@Component
public class ListDisciplinaInteractor implements ListDisciplinaUseCase {

    private final DisciplinaPort disciplinaPort;
    private final CursoPort cursoPort;

    public ListDisciplinaInteractor(final DisciplinaPort disciplinaPort, final CursoPort cursoPort) {
        this.disciplinaPort = disciplinaPort;
        this.cursoPort = cursoPort;
    }

    @Override
    public List<Disciplina> execute(final String codigoCurso) {
        if (codigoCurso == null || codigoCurso.isBlank()) {
            return disciplinaPort.listarAtivas();
        }
        final Curso curso = cursoPort.buscarPorCodigo(codigoCurso)
                .orElseThrow(() -> new IllegalStateException(
                        "Curso não encontrado para o código: " + codigoCurso));
        return disciplinaPort.listarAtivasPorCurso(curso.getId());
    }
}
