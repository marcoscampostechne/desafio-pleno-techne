package br.com.techne.msbackend.application.usecases.interactors;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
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

import br.com.techne.msbackend.application.ports.TurmaPort;
import br.com.techne.msbackend.domain.model.Turma;

@ExtendWith(MockitoExtension.class)
class DeleteTurmaInteractorTest {

    @Mock
    private TurmaPort turmaPort;

    @InjectMocks
    private DeleteTurmaInteractor interactor;

    @Test
    void execute_quandoEncontrada_inativaESalva() {
        final Turma existente = new Turma();
        existente.setAtivo(Boolean.TRUE);
        when(turmaPort.buscarPorCodigo("TUR01")).thenReturn(Optional.of(existente));

        interactor.execute("TUR01");

        final InOrder inOrder = inOrder(turmaPort);
        inOrder.verify(turmaPort).buscarPorCodigo("TUR01");
        inOrder.verify(turmaPort).salvar(existente);
        assertFalse(existente.getAtivo());
    }

    @Test
    void execute_quandoNaoEncontrada_lancaIllegalArgumentException() {
        when(turmaPort.buscarPorCodigo("TUR99")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> interactor.execute("TUR99"));

        verify(turmaPort).buscarPorCodigo("TUR99");
        verify(turmaPort, never()).salvar(any());
    }
}
