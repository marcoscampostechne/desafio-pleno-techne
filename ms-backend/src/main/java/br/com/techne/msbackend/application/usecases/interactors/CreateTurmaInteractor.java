package br.com.techne.msbackend.application.usecases.interactors;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import br.com.techne.msbackend.application.ports.CursoPort;
import br.com.techne.msbackend.application.ports.TurmaPort;
import br.com.techne.msbackend.application.usecases.CreateTurmaUseCase;
import br.com.techne.msbackend.domain.model.Curso;
import br.com.techne.msbackend.domain.model.Turma;
import br.com.techne.msbackend.domain.model.TurnoTurma;

@Component
public class CreateTurmaInteractor implements CreateTurmaUseCase {

    private final TurmaPort turmaPort;
    private final CursoPort cursoPort;

    public CreateTurmaInteractor(final TurmaPort turmaPort, final CursoPort cursoPort) {
        this.turmaPort = turmaPort;
        this.cursoPort = cursoPort;
    }

    @Override
    @Transactional
    public Turma execute(final Turma turma) {
        if (turmaPort.existePorCodigo(turma.getCodigo())) {
            throw new IllegalStateException("Já existe turma com o código: " + turma.getCodigo());
        }

        validarRegras(turma);

        final Curso curso = resolverCursoAtivo(turma.getCodigoCurso());
        turma.setIdCurso(curso.getId());
        turma.setCodigoCurso(curso.getCodigo());
        turma.setTurno(TurnoTurma.from(turma.getTurno()).name());
        turma.setAtivo(Boolean.TRUE);
        return turmaPort.salvar(turma);
    }

    static void validarRegras(final Turma turma) {
        if (turma.getVagas() == null || turma.getVagas() <= 0) {
            throw new IllegalStateException("Vagas deve ser maior que zero");
        }
        if (turma.getSemestre() == null || turma.getSemestre() < 1 || turma.getSemestre() > 2) {
            throw new IllegalStateException("Semestre deve ser 1 ou 2");
        }
        if (turma.getDataInicio() != null && turma.getDataFim() != null
                && turma.getDataFim().isBefore(turma.getDataInicio())) {
            throw new IllegalStateException("Data fim não pode ser anterior à data início");
        }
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
