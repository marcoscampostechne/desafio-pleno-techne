package br.com.techne.msbackend.application.usecases.interactors;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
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
class GetDisciplinaInteractorTest {

    @Mock
    private DisciplinaPort disciplinaPort;

    @Mock
    private CursoPort cursoPort;

    @InjectMocks
    private GetDisciplinaInteractor interactor;

    @Test
    void execute_quandoEncontrada_buscaCursoDepoisDisciplina() {
        final Curso curso = new Curso();
        curso.setId(5L);
        final Disciplina disciplina = new Disciplina();

        when(cursoPort.buscarPorCodigo("CUR01")).thenReturn(Optional.of(curso));
        when(disciplinaPort.buscarPorCursoECodigo(5L, "DISC01")).thenReturn(Optional.of(disciplina));

        final Disciplina resultado = interactor.execute("CUR01", "DISC01");

        assertSame(disciplina, resultado);

        final InOrder inOrder = inOrder(cursoPort, disciplinaPort);
        inOrder.verify(cursoPort).buscarPorCodigo("CUR01");
        inOrder.verify(disciplinaPort).buscarPorCursoECodigo(5L, "DISC01");
    }

    @Test
    void execute_quandoCursoNaoEncontrado_lancaIllegalArgumentException() {
        when(cursoPort.buscarPorCodigo("CUR99")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> interactor.execute("CUR99", "DISC01"));

        verify(cursoPort).buscarPorCodigo("CUR99");
        verify(disciplinaPort, never()).buscarPorCursoECodigo(anyLong(), anyString());
    }

    @Test
    void execute_quandoDisciplinaNaoEncontrada_lancaIllegalArgumentException() {
        final Curso curso = new Curso();
        curso.setId(5L);
        when(cursoPort.buscarPorCodigo("CUR01")).thenReturn(Optional.of(curso));
        when(disciplinaPort.buscarPorCursoECodigo(5L, "DISC99")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> interactor.execute("CUR01", "DISC99"));

        verify(disciplinaPort).buscarPorCursoECodigo(5L, "DISC99");
    }
}
