package br.com.techne.msbackend.application.usecases.interactors;

import java.time.LocalDateTime;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import br.com.techne.msbackend.application.ports.AlunoPort;
import br.com.techne.msbackend.application.ports.CursoPort;
import br.com.techne.msbackend.application.ports.MatriculaPort;
import br.com.techne.msbackend.application.ports.TurmaPort;
import br.com.techne.msbackend.application.ports.UnidadeEnsinoPort;
import br.com.techne.msbackend.application.usecases.CreateMatriculaUseCase;
import br.com.techne.msbackend.domain.model.Aluno;
import br.com.techne.msbackend.domain.model.Curso;
import br.com.techne.msbackend.domain.model.Matricula;
import br.com.techne.msbackend.domain.model.StatusMatricula;
import br.com.techne.msbackend.domain.model.Turma;
import br.com.techne.msbackend.domain.model.UnidadeEnsino;

@Component
public class CreateMatriculaInteractor implements CreateMatriculaUseCase {

    private final MatriculaPort matriculaPort;
    private final AlunoPort alunoPort;
    private final UnidadeEnsinoPort unidadeEnsinoPort;
    private final CursoPort cursoPort;
    private final TurmaPort turmaPort;

    public CreateMatriculaInteractor(
            final MatriculaPort matriculaPort,
            final AlunoPort alunoPort,
            final UnidadeEnsinoPort unidadeEnsinoPort,
            final CursoPort cursoPort,
            final TurmaPort turmaPort) {
        this.matriculaPort = matriculaPort;
        this.alunoPort = alunoPort;
        this.unidadeEnsinoPort = unidadeEnsinoPort;
        this.cursoPort = cursoPort;
        this.turmaPort = turmaPort;
    }

    @Override
    @Transactional
    public Matricula execute(final Matricula matricula) {
        final Aluno aluno = resolverAlunoAtivo(matricula.getRegistroAcademico());
        final UnidadeEnsino unidade = resolverUnidadeAtiva(matricula.getCodigoUnidade());
        final Curso curso = resolverCursoAtivo(matricula.getCodigoCurso(), unidade);
        final Turma turma = resolverTurmaAberta(matricula.getCodigoTurma(), curso);

        if (matriculaPort.existePorAlunoETurma(aluno.getId(), turma.getId())) {
            throw new IllegalStateException(
                    "Aluno já possui matrícula na turma: " + turma.getCodigo());
        }

        if (turma.getVagas() == null || turma.getVagas() <= 0) {
            throw new IllegalStateException("Turma sem vagas disponíveis: " + turma.getCodigo());
        }

        turma.setVagas(turma.getVagas() - 1);
        turmaPort.salvar(turma);

        matricula.setIdAluno(aluno.getId());
        matricula.setRegistroAcademico(aluno.getRegistroAcademico());
        matricula.setIdUnidadeEnsino(unidade.getId());
        matricula.setCodigoUnidade(unidade.getCodigo());
        matricula.setIdCurso(curso.getId());
        matricula.setCodigoCurso(curso.getCodigo());
        matricula.setIdTurma(turma.getId());
        matricula.setCodigoTurma(turma.getCodigo());
        matricula.setStatus(StatusMatricula.PENDENTE.name());
        matricula.setDataMatricula(LocalDateTime.now());

        return matriculaPort.salvar(matricula);
    }

    private Aluno resolverAlunoAtivo(final String registroAcademico) {
        final Aluno aluno = alunoPort.buscarPorRegistroAcademico(registroAcademico)
                .orElseThrow(() -> new IllegalStateException(
                        "Aluno não encontrado para o registro acadêmico: " + registroAcademico));
        if (!Boolean.TRUE.equals(aluno.getAtivo())) {
            throw new IllegalStateException("Aluno inativo: " + registroAcademico);
        }
        return aluno;
    }

    private UnidadeEnsino resolverUnidadeAtiva(final String codigoUnidade) {
        final UnidadeEnsino unidade = unidadeEnsinoPort.buscarPorCodigo(codigoUnidade)
                .orElseThrow(() -> new IllegalStateException(
                        "Unidade de ensino não encontrada para o código: " + codigoUnidade));
        if (!Boolean.TRUE.equals(unidade.getAtivo())) {
            throw new IllegalStateException("Unidade de ensino inativa: " + codigoUnidade);
        }
        return unidade;
    }

    private Curso resolverCursoAtivo(final String codigoCurso, final UnidadeEnsino unidade) {
        final Curso curso = cursoPort.buscarPorCodigo(codigoCurso)
                .orElseThrow(() -> new IllegalStateException(
                        "Curso não encontrado para o código: " + codigoCurso));
        if (!Boolean.TRUE.equals(curso.getAtivo())) {
            throw new IllegalStateException("Curso inativo: " + codigoCurso);
        }
        if (!unidade.getId().equals(curso.getIdUnidadeEnsino())) {
            throw new IllegalStateException(
                    "Curso " + codigoCurso + " não pertence à unidade " + unidade.getCodigo());
        }
        return curso;
    }

    private Turma resolverTurmaAberta(final String codigoTurma, final Curso curso) {
        final Turma turma = turmaPort.buscarPorCodigo(codigoTurma)
                .orElseThrow(() -> new IllegalStateException(
                        "Turma não encontrada para o código: " + codigoTurma));
        if (!Boolean.TRUE.equals(turma.getAtivo())) {
            throw new IllegalStateException("Turma fechada/inativa: " + codigoTurma);
        }
        if (!curso.getId().equals(turma.getIdCurso())) {
            throw new IllegalStateException(
                    "Turma " + codigoTurma + " não pertence ao curso " + curso.getCodigo());
        }
        return turma;
    }
}
