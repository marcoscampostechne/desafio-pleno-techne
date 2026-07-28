package br.com.techne.msbackend.application.usecases.interactors;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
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
class ListDisciplinaInteractorTest {

    @Mock
    private DisciplinaPort disciplinaPort;

    @Mock
    private CursoPort cursoPort;

    @InjectMocks
    private ListDisciplinaInteractor interactor;

    @Test
    void execute_quandoCodigoCursoNulo_listaTodasAtivas() {
        final List<Disciplina> ativas = List.of(new Disciplina());
        when(disciplinaPort.listarAtivas()).thenReturn(ativas);

        final List<Disciplina> resultado = interactor.execute(null);

        assertSame(ativas, resultado);
        verify(disciplinaPort).listarAtivas();
        verify(cursoPort, never()).buscarPorCodigo(org.mockito.ArgumentMatchers.any());
        verify(disciplinaPort, never()).listarAtivasPorCurso(anyLong());
    }

    @Test
    void execute_quandoCodigoCursoEmBranco_listaTodasAtivas() {
        final List<Disciplina> ativas = List.of(new Disciplina());
        when(disciplinaPort.listarAtivas()).thenReturn(ativas);

        final List<Disciplina> resultado = interactor.execute("   ");

        assertSame(ativas, resultado);
        verify(disciplinaPort).listarAtivas();
        verify(cursoPort, never()).buscarPorCodigo(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void execute_quandoCodigoCursoInformado_buscaCursoEListaPorCurso() {
        final Curso curso = new Curso();
        curso.setId(5L);
        final List<Disciplina> ativas = List.of(new Disciplina());

        when(cursoPort.buscarPorCodigo("CUR01")).thenReturn(Optional.of(curso));
        when(disciplinaPort.listarAtivasPorCurso(5L)).thenReturn(ativas);

        final List<Disciplina> resultado = interactor.execute("CUR01");

        assertSame(ativas, resultado);

        final InOrder inOrder = inOrder(cursoPort, disciplinaPort);
        inOrder.verify(cursoPort).buscarPorCodigo("CUR01");
        inOrder.verify(disciplinaPort).listarAtivasPorCurso(5L);
        verify(disciplinaPort, never()).listarAtivas();
    }

    @Test
    void execute_quandoCursoNaoEncontrado_lancaIllegalStateException() {
        when(cursoPort.buscarPorCodigo("CUR99")).thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class, () -> interactor.execute("CUR99"));

        verify(cursoPort).buscarPorCodigo("CUR99");
        verify(disciplinaPort, never()).listarAtivasPorCurso(anyLong());
    }
}
