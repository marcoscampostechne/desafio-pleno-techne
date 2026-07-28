package br.com.techne.msbackend.application.usecases.interactors;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.com.techne.msbackend.application.ports.CursoPort;
import br.com.techne.msbackend.domain.model.Curso;

@ExtendWith(MockitoExtension.class)
class GetCursoInteractorTest {

    @Mock
    private CursoPort cursoPort;

    @InjectMocks
    private GetCursoInteractor interactor;

    @Test
    void execute_quandoEncontrado_retornaCursoDoPort() {
        final Curso curso = new Curso();
        when(cursoPort.buscarPorCodigo("CUR01")).thenReturn(Optional.of(curso));

        final Curso resultado = interactor.execute("CUR01");

        assertSame(curso, resultado);
        verify(cursoPort).buscarPorCodigo("CUR01");
    }

    @Test
    void execute_quandoNaoEncontrado_lancaIllegalArgumentException() {
        when(cursoPort.buscarPorCodigo("CUR99")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> interactor.execute("CUR99"));

        verify(cursoPort).buscarPorCodigo("CUR99");
    }
}
