package br.com.techne.msbackend.application.usecases.interactors;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import br.com.techne.msbackend.application.ports.CursoPort;
import br.com.techne.msbackend.application.ports.TurmaPort;
import br.com.techne.msbackend.application.usecases.UpdateTurmaUseCase;
import br.com.techne.msbackend.domain.model.Curso;
import br.com.techne.msbackend.domain.model.Turma;
import br.com.techne.msbackend.domain.model.TurnoTurma;

@Component
public class UpdateTurmaInteractor implements UpdateTurmaUseCase {

    private final TurmaPort turmaPort;
    private final CursoPort cursoPort;

    public UpdateTurmaInteractor(final TurmaPort turmaPort, final CursoPort cursoPort) {
        this.turmaPort = turmaPort;
        this.cursoPort = cursoPort;
    }

    @Override
    @Transactional
    public Turma execute(final String codigo, final Turma dados) {
        final Turma existente = turmaPort.buscarPorCodigo(codigo)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Turma não encontrada para o código: " + codigo));

        CreateTurmaInteractor.validarRegras(dados);

        final Curso curso = cursoPort.buscarPorCodigo(dados.getCodigoCurso())
                .orElseThrow(() -> new IllegalStateException(
                        "Curso não encontrado para o código: " + dados.getCodigoCurso()));
        if (!Boolean.TRUE.equals(curso.getAtivo())) {
            throw new IllegalStateException("Curso inativo: " + dados.getCodigoCurso());
        }

        existente.setIdCurso(curso.getId());
        existente.setCodigoCurso(curso.getCodigo());
        existente.setNome(dados.getNome());
        existente.setAnoLetivo(dados.getAnoLetivo());
        existente.setSemestre(dados.getSemestre());
        existente.setTurno(TurnoTurma.from(dados.getTurno()).name());
        existente.setVagas(dados.getVagas());
        existente.setDataInicio(dados.getDataInicio());
        existente.setDataFim(dados.getDataFim());
        if (dados.getAtivo() != null) {
            existente.setAtivo(dados.getAtivo());
        }
        return turmaPort.salvar(existente);
    }
}
