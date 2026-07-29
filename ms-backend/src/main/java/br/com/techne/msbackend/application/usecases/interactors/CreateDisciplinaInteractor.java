package br.com.techne.msbackend.application.usecases.interactors;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import br.com.techne.msbackend.application.ports.CursoPort;
import br.com.techne.msbackend.application.ports.DisciplinaPort;
import br.com.techne.msbackend.application.usecases.CreateDisciplinaUseCase;
import br.com.techne.msbackend.domain.model.Curso;
import br.com.techne.msbackend.domain.model.Disciplina;

@Component
public class CreateDisciplinaInteractor implements CreateDisciplinaUseCase {

    private final DisciplinaPort disciplinaPort;
    private final CursoPort cursoPort;

    public CreateDisciplinaInteractor(final DisciplinaPort disciplinaPort, final CursoPort cursoPort) {
        this.disciplinaPort = disciplinaPort;
        this.cursoPort = cursoPort;
    }

    @Override
    @Transactional
    public Disciplina execute(final Disciplina disciplina) {
        final Curso curso = resolverCursoAtivo(disciplina.getCodigoCurso());

        if (disciplinaPort.existePorCursoECodigo(curso.getId(), disciplina.getCodigo())) {
            throw new IllegalStateException(
                    "Já existe disciplina com o código " + disciplina.getCodigo()
                            + " no curso " + curso.getCodigo());
        }

        disciplina.setIdCurso(curso.getId());
        disciplina.setCodigoCurso(curso.getCodigo());
        disciplina.setAtivo(Boolean.TRUE);
        return disciplinaPort.salvar(disciplina);
    }

    private Curso resolverCursoAtivo(final String codigoCurso) {
        final Curso curso = cursoPort.buscarPorCodigo(codigoCurso)
                .orElseThrow(() -> new IllegalStateException(
                        "Curso não encontrado para o código: " + codigoCurso));
        if (!Boolean.TRUE.equals(curso.getAtivo())) {
            throw new IllegalStateException("Curso inativo: " + codigoCurso);
        }
        return curso;
    }
}
