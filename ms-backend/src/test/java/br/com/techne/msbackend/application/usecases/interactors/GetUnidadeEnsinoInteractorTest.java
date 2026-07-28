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

import br.com.techne.msbackend.application.ports.UnidadeEnsinoPort;
import br.com.techne.msbackend.domain.model.UnidadeEnsino;

@ExtendWith(MockitoExtension.class)
class GetUnidadeEnsinoInteractorTest {

    @Mock
    private UnidadeEnsinoPort unidadeEnsinoPort;

    @InjectMocks
    private GetUnidadeEnsinoInteractor interactor;

    @Test
    void execute_quandoEncontrada_retornaUnidadeDoPort() {
        final UnidadeEnsino unidade = new UnidadeEnsino();
        when(unidadeEnsinoPort.buscarPorCodigo("UE01")).thenReturn(Optional.of(unidade));

        final UnidadeEnsino resultado = interactor.execute("UE01");

        assertSame(unidade, resultado);
        verify(unidadeEnsinoPort).buscarPorCodigo("UE01");
    }

    @Test
    void execute_quandoNaoEncontrada_lancaIllegalArgumentException() {
        when(unidadeEnsinoPort.buscarPorCodigo("UE99")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> interactor.execute("UE99"));

        verify(unidadeEnsinoPort).buscarPorCodigo("UE99");
    }
}
