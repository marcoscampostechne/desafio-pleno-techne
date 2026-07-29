package br.com.techne.msbackend.application.usecases.interactors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.com.techne.msbackend.application.ports.AlunoPort;
import br.com.techne.msbackend.application.ports.CursoPort;
import br.com.techne.msbackend.application.ports.MatriculaPort;
import br.com.techne.msbackend.application.ports.TurmaPort;
import br.com.techne.msbackend.application.ports.UnidadeEnsinoPort;
import br.com.techne.msbackend.domain.model.Aluno;
import br.com.techne.msbackend.domain.model.Curso;
import br.com.techne.msbackend.domain.model.Matricula;
import br.com.techne.msbackend.domain.model.StatusMatricula;
import br.com.techne.msbackend.domain.model.Turma;
import br.com.techne.msbackend.domain.model.UnidadeEnsino;

@ExtendWith(MockitoExtension.class)
class CreateMatriculaInteractorTest {

    @Mock
    private MatriculaPort matriculaPort;

    @Mock
    private AlunoPort alunoPort;

    @Mock
    private UnidadeEnsinoPort unidadeEnsinoPort;

    @Mock
    private CursoPort cursoPort;

    @Mock
    private TurmaPort turmaPort;

    @InjectMocks
    private CreateMatriculaInteractor interactor;

    @Test
    void execute_quandoValido_criaComStatusPendente() {
        final Matricula entrada = novaEntrada();
        final Aluno aluno = alunoAtivo(1L, "2026000001");
        final UnidadeEnsino unidade = unidadeAtiva(10L, "UE-SP");
        final Curso curso = cursoAtivo(20L, "ADS", 10L);
        final Turma turma = turmaAberta(30L, "ADS-SP-2026-1A", 20L, 40);
        final Matricula salva = new Matricula();
        salva.setId(99L);
        salva.setStatus(StatusMatricula.PENDENTE.name());

        when(alunoPort.buscarPorRegistroAcademico("2026000001")).thenReturn(Optional.of(aluno));
        when(unidadeEnsinoPort.buscarPorCodigo("UE-SP")).thenReturn(Optional.of(unidade));
        when(cursoPort.buscarPorCodigo("ADS")).thenReturn(Optional.of(curso));
        when(turmaPort.buscarPorCodigo("ADS-SP-2026-1A")).thenReturn(Optional.of(turma));
        when(matriculaPort.existePorAlunoETurma(1L, 30L)).thenReturn(false);
        when(turmaPort.salvar(turma)).thenReturn(turma);
        when(matriculaPort.salvar(entrada)).thenReturn(salva);

        final Matricula resultado = interactor.execute(entrada);

        assertSame(salva, resultado);
        assertEquals(1L, entrada.getIdAluno());
        assertEquals(10L, entrada.getIdUnidadeEnsino());
        assertEquals(20L, entrada.getIdCurso());
        assertEquals(30L, entrada.getIdTurma());
        assertEquals(39, turma.getVagas());
        assertEquals(StatusMatricula.PENDENTE.name(), entrada.getStatus());
        verify(turmaPort).salvar(turma);
        verify(matriculaPort).salvar(entrada);
    }

    @Test
    void execute_quandoTurmaInativa_lancaExcecao() {
        final Matricula entrada = novaEntrada();
        final Turma turma = turmaAberta(30L, "ADS-SP-2026-1A", 20L, 40);
        turma.setAtivo(Boolean.FALSE);

        when(alunoPort.buscarPorRegistroAcademico("2026000001")).thenReturn(Optional.of(alunoAtivo(1L, "2026000001")));
        when(unidadeEnsinoPort.buscarPorCodigo("UE-SP")).thenReturn(Optional.of(unidadeAtiva(10L, "UE-SP")));
        when(cursoPort.buscarPorCodigo("ADS")).thenReturn(Optional.of(cursoAtivo(20L, "ADS", 10L)));
        when(turmaPort.buscarPorCodigo("ADS-SP-2026-1A")).thenReturn(Optional.of(turma));

        assertThrows(IllegalStateException.class, () -> interactor.execute(entrada));
        verify(matriculaPort, never()).salvar(any());
    }

    @Test
    void execute_quandoSemVagas_lancaExcecao() {
        final Matricula entrada = novaEntrada();
        final Turma turma = turmaAberta(30L, "ADS-SP-2026-1A", 20L, 0);

        when(alunoPort.buscarPorRegistroAcademico("2026000001")).thenReturn(Optional.of(alunoAtivo(1L, "2026000001")));
        when(unidadeEnsinoPort.buscarPorCodigo("UE-SP")).thenReturn(Optional.of(unidadeAtiva(10L, "UE-SP")));
        when(cursoPort.buscarPorCodigo("ADS")).thenReturn(Optional.of(cursoAtivo(20L, "ADS", 10L)));
        when(turmaPort.buscarPorCodigo("ADS-SP-2026-1A")).thenReturn(Optional.of(turma));
        when(matriculaPort.existePorAlunoETurma(1L, 30L)).thenReturn(false);

        assertThrows(IllegalStateException.class, () -> interactor.execute(entrada));
        verify(matriculaPort, never()).salvar(any());
    }

    @Test
    void execute_quandoJaMatriculado_lancaExcecao() {
        final Matricula entrada = novaEntrada();

        when(alunoPort.buscarPorRegistroAcademico("2026000001")).thenReturn(Optional.of(alunoAtivo(1L, "2026000001")));
        when(unidadeEnsinoPort.buscarPorCodigo("UE-SP")).thenReturn(Optional.of(unidadeAtiva(10L, "UE-SP")));
        when(cursoPort.buscarPorCodigo("ADS")).thenReturn(Optional.of(cursoAtivo(20L, "ADS", 10L)));
        when(turmaPort.buscarPorCodigo("ADS-SP-2026-1A"))
                .thenReturn(Optional.of(turmaAberta(30L, "ADS-SP-2026-1A", 20L, 40)));
        when(matriculaPort.existePorAlunoETurma(1L, 30L)).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> interactor.execute(entrada));
        verify(matriculaPort, never()).salvar(any());
    }

    @Test
    void execute_quandoCursoNaoPertenceAUnidade_lancaExcecao() {
        final Matricula entrada = novaEntrada();

        when(alunoPort.buscarPorRegistroAcademico("2026000001")).thenReturn(Optional.of(alunoAtivo(1L, "2026000001")));
        when(unidadeEnsinoPort.buscarPorCodigo("UE-SP")).thenReturn(Optional.of(unidadeAtiva(10L, "UE-SP")));
        when(cursoPort.buscarPorCodigo("ADS")).thenReturn(Optional.of(cursoAtivo(20L, "ADS", 99L)));

        assertThrows(IllegalStateException.class, () -> interactor.execute(entrada));
        verify(turmaPort, never()).buscarPorCodigo(any());
        verify(matriculaPort, never()).salvar(any());
    }

    private static Matricula novaEntrada() {
        final Matricula matricula = new Matricula();
        matricula.setRegistroAcademico("2026000001");
        matricula.setCodigoUnidade("UE-SP");
        matricula.setCodigoCurso("ADS");
        matricula.setCodigoTurma("ADS-SP-2026-1A");
        return matricula;
    }

    private static Aluno alunoAtivo(final Long id, final String registro) {
        final Aluno aluno = new Aluno();
        aluno.setId(id);
        aluno.setRegistroAcademico(registro);
        aluno.setAtivo(Boolean.TRUE);
        return aluno;
    }

    private static UnidadeEnsino unidadeAtiva(final Long id, final String codigo) {
        final UnidadeEnsino unidade = new UnidadeEnsino();
        unidade.setId(id);
        unidade.setCodigo(codigo);
        unidade.setAtivo(Boolean.TRUE);
        return unidade;
    }

    private static Curso cursoAtivo(final Long id, final String codigo, final Long idUnidade) {
        final Curso curso = new Curso();
        curso.setId(id);
        curso.setCodigo(codigo);
        curso.setIdUnidadeEnsino(idUnidade);
        curso.setAtivo(Boolean.TRUE);
        return curso;
    }

    private static Turma turmaAberta(
            final Long id, final String codigo, final Long idCurso, final Integer vagas) {
        final Turma turma = new Turma();
        turma.setId(id);
        turma.setCodigo(codigo);
        turma.setIdCurso(idCurso);
        turma.setVagas(vagas);
        turma.setAtivo(Boolean.TRUE);
        return turma;
    }
}
