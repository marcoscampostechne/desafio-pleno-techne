package br.com.techne.msbackend.application.usecases.interactors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.com.techne.msbackend.application.ports.CursoPort;
import br.com.techne.msbackend.application.ports.TurmaPort;
import br.com.techne.msbackend.domain.model.Curso;
import br.com.techne.msbackend.domain.model.Turma;

@ExtendWith(MockitoExtension.class)
class CreateTurmaInteractorTest {

    @Mock
    private TurmaPort turmaPort;

    @Mock
    private CursoPort cursoPort;

    @InjectMocks
    private CreateTurmaInteractor interactor;

    @Test
    void execute_quandoValido_resolveCursoNormalizaTurnoESalva() {
        final Turma turma = novaTurma("TUR01", "CUR01", "noturno");
        final Curso curso = cursoAtivo(7L, "CUR01");
        final Turma salva = new Turma();

        when(turmaPort.existePorCodigo("TUR01")).thenReturn(false);
        when(cursoPort.buscarPorCodigo("CUR01")).thenReturn(Optional.of(curso));
        when(turmaPort.salvar(turma)).thenReturn(salva);

        final Turma resultado = interactor.execute(turma);

        assertSame(salva, resultado);
        assertEquals(7L, turma.getIdCurso());
        assertEquals("CUR01", turma.getCodigoCurso());
        assertEquals("NOTURNO", turma.getTurno());
        assertTrue(turma.getAtivo());

        final InOrder inOrder = inOrder(turmaPort, cursoPort);
        inOrder.verify(turmaPort).existePorCodigo("TUR01");
        inOrder.verify(cursoPort).buscarPorCodigo("CUR01");
        inOrder.verify(turmaPort).salvar(turma);
    }

    @Test
    void execute_quandoCodigoJaExiste_lancaExcecaoENaoValidaCurso() {
        final Turma turma = novaTurma("TUR01", "CUR01", "NOTURNO");
        when(turmaPort.existePorCodigo("TUR01")).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> interactor.execute(turma));

        verify(turmaPort).existePorCodigo("TUR01");
        verify(cursoPort, never()).buscarPorCodigo(any());
        verify(turmaPort, never()).salvar(any());
    }

    @Test
    void execute_quandoVagasInvalidas_lancaExcecaoAntesDeBuscarCurso() {
        final Turma turma = novaTurma("TUR01", "CUR01", "NOTURNO");
        turma.setVagas(0);
        when(turmaPort.existePorCodigo("TUR01")).thenReturn(false);

        assertThrows(IllegalStateException.class, () -> interactor.execute(turma));

        verify(cursoPort, never()).buscarPorCodigo(any());
        verify(turmaPort, never()).salvar(any());
    }

    @Test
    void execute_quandoCursoNaoEncontrado_lancaExcecaoENaoSalva() {
        final Turma turma = novaTurma("TUR01", "CUR99", "NOTURNO");
        when(turmaPort.existePorCodigo("TUR01")).thenReturn(false);
        when(cursoPort.buscarPorCodigo("CUR99")).thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class, () -> interactor.execute(turma));

        verify(cursoPort).buscarPorCodigo("CUR99");
        verify(turmaPort, never()).salvar(any());
    }

    @Test
    void execute_quandoCursoInativo_lancaExcecaoENaoSalva() {
        final Turma turma = novaTurma("TUR01", "CUR01", "NOTURNO");
        final Curso curso = cursoAtivo(7L, "CUR01");
        curso.setAtivo(Boolean.FALSE);
        when(turmaPort.existePorCodigo("TUR01")).thenReturn(false);
        when(cursoPort.buscarPorCodigo("CUR01")).thenReturn(Optional.of(curso));

        assertThrows(IllegalStateException.class, () -> interactor.execute(turma));

        verify(cursoPort).buscarPorCodigo("CUR01");
        verify(turmaPort, never()).salvar(any());
    }

    private static Turma novaTurma(final String codigo, final String codigoCurso, final String turno) {
        final Turma turma = new Turma();
        turma.setCodigo(codigo);
        turma.setCodigoCurso(codigoCurso);
        turma.setNome("Turma A");
        turma.setAnoLetivo(2026);
        turma.setSemestre(1);
        turma.setTurno(turno);
        turma.setVagas(40);
        turma.setDataInicio(LocalDate.of(2026, 2, 1));
        turma.setDataFim(LocalDate.of(2026, 6, 30));
        return turma;
    }

    private static Curso cursoAtivo(final Long id, final String codigo) {
        final Curso curso = new Curso();
        curso.setId(id);
        curso.setCodigo(codigo);
        curso.setAtivo(Boolean.TRUE);
        return curso;
    }
}
