package br.com.techne.msbackend.application.usecases.interactors;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import br.com.techne.msbackend.application.ports.CursoPort;
import br.com.techne.msbackend.application.ports.DisciplinaPort;
import br.com.techne.msbackend.application.usecases.UpdateDisciplinaUseCase;
import br.com.techne.msbackend.domain.model.Curso;
import br.com.techne.msbackend.domain.model.Disciplina;

@Component
public class UpdateDisciplinaInteractor implements UpdateDisciplinaUseCase {

    private final DisciplinaPort disciplinaPort;
    private final CursoPort cursoPort;

    public UpdateDisciplinaInteractor(final DisciplinaPort disciplinaPort, final CursoPort cursoPort) {
        this.disciplinaPort = disciplinaPort;
        this.cursoPort = cursoPort;
    }

    @Override
    @Transactional
    public Disciplina execute(final String codigoCurso, final String codigoDisciplina, final Disciplina dados) {
        final Curso curso = cursoPort.buscarPorCodigo(codigoCurso)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Curso não encontrado para o código: " + codigoCurso));
        final Disciplina existente = disciplinaPort.buscarPorCursoECodigo(curso.getId(), codigoDisciplina)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Disciplina não encontrada para o código " + codigoDisciplina
                                + " no curso " + codigoCurso));

        existente.setNome(dados.getNome());
        existente.setCargaHoraria(dados.getCargaHoraria());
        existente.setPeriodo(dados.getPeriodo());
        if (dados.getAtivo() != null) {
            existente.setAtivo(dados.getAtivo());
        }
        return disciplinaPort.salvar(existente);
    }
}
