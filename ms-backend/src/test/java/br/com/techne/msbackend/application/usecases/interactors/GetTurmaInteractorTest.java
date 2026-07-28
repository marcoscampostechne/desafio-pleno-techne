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

import br.com.techne.msbackend.application.ports.TurmaPort;
import br.com.techne.msbackend.domain.model.Turma;

@ExtendWith(MockitoExtension.class)
class GetTurmaInteractorTest {

    @Mock
    private TurmaPort turmaPort;

    @InjectMocks
    private GetTurmaInteractor interactor;

    @Test
    void execute_quandoEncontrada_retornaTurmaDoPort() {
        final Turma turma = new Turma();
        when(turmaPort.buscarPorCodigo("TUR01")).thenReturn(Optional.of(turma));

        final Turma resultado = interactor.execute("TUR01");

        assertSame(turma, resultado);
        verify(turmaPort).buscarPorCodigo("TUR01");
    }

    @Test
    void execute_quandoNaoEncontrada_lancaIllegalArgumentException() {
        when(turmaPort.buscarPorCodigo("TUR99")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> interactor.execute("TUR99"));

        verify(turmaPort).buscarPorCodigo("TUR99");
    }
}
