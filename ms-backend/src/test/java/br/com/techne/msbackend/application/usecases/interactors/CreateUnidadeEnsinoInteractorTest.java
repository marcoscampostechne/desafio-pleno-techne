package br.com.techne.msbackend.application.usecases.interactors;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.com.techne.msbackend.application.ports.UnidadeEnsinoPort;
import br.com.techne.msbackend.domain.model.UnidadeEnsino;

@ExtendWith(MockitoExtension.class)
class CreateUnidadeEnsinoInteractorTest {

    @Mock
    private UnidadeEnsinoPort unidadeEnsinoPort;

    @InjectMocks
    private CreateUnidadeEnsinoInteractor interactor;

    @Test
    void execute_quandoCodigoECnpjUnicos_ativaESalva() {
        final UnidadeEnsino unidade = novaUnidade("UE01", "12345678000199");
        final UnidadeEnsino salva = new UnidadeEnsino();
        when(unidadeEnsinoPort.existePorCodigo("UE01")).thenReturn(false);
        when(unidadeEnsinoPort.existePorCnpj("12345678000199")).thenReturn(false);
        when(unidadeEnsinoPort.salvar(unidade)).thenReturn(salva);

        final UnidadeEnsino resultado = interactor.execute(unidade);

        assertSame(salva, resultado);
        assertTrue(unidade.getAtivo());

        final InOrder inOrder = inOrder(unidadeEnsinoPort);
        inOrder.verify(unidadeEnsinoPort).existePorCodigo("UE01");
        inOrder.verify(unidadeEnsinoPort).existePorCnpj("12345678000199");
        inOrder.verify(unidadeEnsinoPort).salvar(unidade);
    }

    @Test
    void execute_quandoCnpjNulo_naoConsultaExistePorCnpj() {
        final UnidadeEnsino unidade = novaUnidade("UE01", null);
        when(unidadeEnsinoPort.existePorCodigo("UE01")).thenReturn(false);
        when(unidadeEnsinoPort.salvar(unidade)).thenReturn(unidade);

        interactor.execute(unidade);

        verify(unidadeEnsinoPort).existePorCodigo("UE01");
        verify(unidadeEnsinoPort, never()).existePorCnpj(any());
        verify(unidadeEnsinoPort).salvar(unidade);
    }

    @Test
    void execute_quandoCodigoJaExiste_lancaExcecaoENaoSalva() {
        final UnidadeEnsino unidade = novaUnidade("UE01", "12345678000199");
        when(unidadeEnsinoPort.existePorCodigo("UE01")).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> interactor.execute(unidade));

        verify(unidadeEnsinoPort).existePorCodigo("UE01");
        verify(unidadeEnsinoPort, never()).existePorCnpj(any());
        verify(unidadeEnsinoPort, never()).salvar(any());
    }

    @Test
    void execute_quandoCnpjJaExiste_lancaExcecaoENaoSalva() {
        final UnidadeEnsino unidade = novaUnidade("UE01", "12345678000199");
        when(unidadeEnsinoPort.existePorCodigo("UE01")).thenReturn(false);
        when(unidadeEnsinoPort.existePorCnpj("12345678000199")).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> interactor.execute(unidade));

        final InOrder inOrder = inOrder(unidadeEnsinoPort);
        inOrder.verify(unidadeEnsinoPort).existePorCodigo("UE01");
        inOrder.verify(unidadeEnsinoPort).existePorCnpj("12345678000199");
        verify(unidadeEnsinoPort, never()).salvar(any());
    }

    private static UnidadeEnsino novaUnidade(final String codigo, final String cnpj) {
        final UnidadeEnsino unidade = new UnidadeEnsino();
        unidade.setCodigo(codigo);
        unidade.setNome("Campus Centro");
        unidade.setCnpj(cnpj);
        return unidade;
    }
}
