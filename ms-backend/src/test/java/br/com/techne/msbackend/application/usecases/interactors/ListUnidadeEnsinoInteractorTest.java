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

import br.com.techne.msbackend.application.model.PageResult;
import br.com.techne.msbackend.application.ports.UnidadeEnsinoPort;
import br.com.techne.msbackend.domain.model.UnidadeEnsino;

@ExtendWith(MockitoExtension.class)
class ListUnidadeEnsinoInteractorTest {

    @Mock
    private UnidadeEnsinoPort unidadeEnsinoPort;

    @InjectMocks
    private ListUnidadeEnsinoInteractor interactor;

    @Test
    void execute_delegaListarAtivasAoPort() {
        final PageResult<UnidadeEnsino> page = new PageResult<>(List.of(new UnidadeEnsino()), 0, 10, 1);
        when(unidadeEnsinoPort.listarAtivas(0, 10)).thenReturn(page);

        final PageResult<UnidadeEnsino> resultado = interactor.execute(0, 10);

        assertSame(page, resultado);
        verify(unidadeEnsinoPort).listarAtivas(0, 10);
    }
}
