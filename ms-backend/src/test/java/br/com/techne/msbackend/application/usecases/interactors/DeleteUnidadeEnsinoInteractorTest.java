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

import br.com.techne.msbackend.application.ports.UnidadeEnsinoPort;
import br.com.techne.msbackend.domain.model.UnidadeEnsino;

@ExtendWith(MockitoExtension.class)
class DeleteUnidadeEnsinoInteractorTest {

    @Mock
    private UnidadeEnsinoPort unidadeEnsinoPort;

    @InjectMocks
    private DeleteUnidadeEnsinoInteractor interactor;

    @Test
    void execute_quandoEncontrada_inativaESalva() {
        final UnidadeEnsino existente = new UnidadeEnsino();
        existente.setAtivo(Boolean.TRUE);
        when(unidadeEnsinoPort.buscarPorCodigo("UE01")).thenReturn(Optional.of(existente));

        interactor.execute("UE01");

        final InOrder inOrder = inOrder(unidadeEnsinoPort);
        inOrder.verify(unidadeEnsinoPort).buscarPorCodigo("UE01");
        inOrder.verify(unidadeEnsinoPort).salvar(existente);
        assertFalse(existente.getAtivo());
    }

    @Test
    void execute_quandoNaoEncontrada_lancaIllegalArgumentException() {
        when(unidadeEnsinoPort.buscarPorCodigo("UE99")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> interactor.execute("UE99"));

        verify(unidadeEnsinoPort).buscarPorCodigo("UE99");
        verify(unidadeEnsinoPort, never()).salvar(any());
    }
}
