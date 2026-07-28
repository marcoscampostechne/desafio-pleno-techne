package br.com.techne.msbackend.application.usecases.interactors;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.com.techne.msbackend.application.ports.CursoPort;
import br.com.techne.msbackend.domain.model.Curso;

@ExtendWith(MockitoExtension.class)
class ListCursoInteractorTest {

    @Mock
    private CursoPort cursoPort;

    @InjectMocks
    private ListCursoInteractor interactor;

    @Test
    void execute_delegaListarAtivosAoPort() {
        final List<Curso> ativos = List.of(new Curso());
        when(cursoPort.listarAtivos()).thenReturn(ativos);

        final List<Curso> resultado = interactor.execute();

        assertSame(ativos, resultado);
        verify(cursoPort).listarAtivos();
    }
}
