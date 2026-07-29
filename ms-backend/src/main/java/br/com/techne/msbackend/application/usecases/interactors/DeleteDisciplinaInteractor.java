package br.com.techne.msbackend.application.usecases.interactors;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import br.com.techne.msbackend.application.ports.CursoPort;
import br.com.techne.msbackend.application.ports.DisciplinaPort;
import br.com.techne.msbackend.application.usecases.DeleteDisciplinaUseCase;
import br.com.techne.msbackend.domain.model.Curso;
import br.com.techne.msbackend.domain.model.Disciplina;

@Component
public class DeleteDisciplinaInteractor implements DeleteDisciplinaUseCase {

    private final DisciplinaPort disciplinaPort;
    private final CursoPort cursoPort;

    public DeleteDisciplinaInteractor(final DisciplinaPort disciplinaPort, final CursoPort cursoPort) {
        this.disciplinaPort = disciplinaPort;
        this.cursoPort = cursoPort;
    }

    @Override
    @Transactional
    public void execute(final String codigoCurso, final String codigoDisciplina) {
        final Curso curso = cursoPort.buscarPorCodigo(codigoCurso)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Curso não encontrado para o código: " + codigoCurso));
        final Disciplina existente = disciplinaPort.buscarPorCursoECodigo(curso.getId(), codigoDisciplina)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Disciplina não encontrada para o código " + codigoDisciplina
                                + " no curso " + codigoCurso));
        existente.setAtivo(Boolean.FALSE);
        disciplinaPort.salvar(existente);
    }
}
