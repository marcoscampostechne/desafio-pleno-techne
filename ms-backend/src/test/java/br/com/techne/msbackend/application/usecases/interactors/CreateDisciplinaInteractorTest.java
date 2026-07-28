package br.com.techne.msbackend.application.usecases.interactors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.com.techne.msbackend.application.ports.CursoPort;
import br.com.techne.msbackend.application.ports.DisciplinaPort;
import br.com.techne.msbackend.domain.model.Curso;
import br.com.techne.msbackend.domain.model.Disciplina;

@ExtendWith(MockitoExtension.class)
class CreateDisciplinaInteractorTest {

    @Mock
    private DisciplinaPort disciplinaPort;

    @Mock
    private CursoPort cursoPort;

    @InjectMocks
    private CreateDisciplinaInteractor interactor;

    @Test
    void execute_quandoValido_resolveCursoESalva() {
        final Disciplina disciplina = novaDisciplina("CUR01", "DISC01");
        final Curso curso = cursoAtivo(5L, "CUR01");
        final Disciplina salva = new Disciplina();

        when(cursoPort.buscarPorCodigo("CUR01")).thenReturn(Optional.of(curso));
        when(disciplinaPort.existePorCursoECodigo(5L, "DISC01")).thenReturn(false);
        when(disciplinaPort.salvar(disciplina)).thenReturn(salva);

        final Disciplina resultado = interactor.execute(disciplina);

        assertSame(salva, resultado);
        assertEquals(5L, disciplina.getIdCurso());
        assertEquals("CUR01", disciplina.getCodigoCurso());
        assertTrue(disciplina.getAtivo());

        final InOrder inOrder = inOrder(cursoPort, disciplinaPort);
        inOrder.verify(cursoPort).buscarPorCodigo("CUR01");
        inOrder.verify(disciplinaPort).existePorCursoECodigo(5L, "DISC01");
        inOrder.verify(disciplinaPort).salvar(disciplina);
    }

    @Test
    void execute_quandoCursoNaoEncontrado_lancaExcecaoENaoSalva() {
        when(cursoPort.buscarPorCodigo("CUR99")).thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class,
                () -> interactor.execute(novaDisciplina("CUR99", "DISC01")));

        verify(cursoPort).buscarPorCodigo("CUR99");
        verify(disciplinaPort, never()).existePorCursoECodigo(anyLong(), anyString());
        verify(disciplinaPort, never()).salvar(any());
    }

    @Test
    void execute_quandoCursoInativo_lancaExcecaoENaoSalva() {
        final Curso curso = cursoAtivo(5L, "CUR01");
        curso.setAtivo(Boolean.FALSE);
        when(cursoPort.buscarPorCodigo("CUR01")).thenReturn(Optional.of(curso));

        assertThrows(IllegalStateException.class,
                () -> interactor.execute(novaDisciplina("CUR01", "DISC01")));

        verify(disciplinaPort, never()).existePorCursoECodigo(anyLong(), anyString());
        verify(disciplinaPort, never()).salvar(any());
    }

    @Test
    void execute_quandoCodigoJaExisteNoCurso_lancaExcecaoENaoSalva() {
        when(cursoPort.buscarPorCodigo("CUR01")).thenReturn(Optional.of(cursoAtivo(5L, "CUR01")));
        when(disciplinaPort.existePorCursoECodigo(5L, "DISC01")).thenReturn(true);

        assertThrows(IllegalStateException.class,
                () -> interactor.execute(novaDisciplina("CUR01", "DISC01")));

        verify(disciplinaPort).existePorCursoECodigo(5L, "DISC01");
        verify(disciplinaPort, never()).salvar(any());
    }

    private static Disciplina novaDisciplina(final String codigoCurso, final String codigo) {
        final Disciplina disciplina = new Disciplina();
        disciplina.setCodigoCurso(codigoCurso);
        disciplina.setCodigo(codigo);
        disciplina.setNome("Cálculo");
        disciplina.setCargaHoraria(80);
        disciplina.setPeriodo(1);
        return disciplina;
    }

    private static Curso cursoAtivo(final Long id, final String codigo) {
        final Curso curso = new Curso();
        curso.setId(id);
        curso.setCodigo(codigo);
        curso.setAtivo(Boolean.TRUE);
        return curso;
    }
}
