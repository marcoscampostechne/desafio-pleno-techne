package br.com.techne.msbackend.application.usecases.interactors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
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

import br.com.techne.msbackend.application.ports.UnidadeEnsinoPort;
import br.com.techne.msbackend.domain.model.UnidadeEnsino;

@ExtendWith(MockitoExtension.class)
class UpdateUnidadeEnsinoInteractorTest {

    @Mock
    private UnidadeEnsinoPort unidadeEnsinoPort;

    @InjectMocks
    private UpdateUnidadeEnsinoInteractor interactor;

    @Test
    void execute_quandoValido_atualizaExistenteESalva() {
        final UnidadeEnsino existente = unidadeExistente();
        final UnidadeEnsino dados = novosDados("99999999000100", false);
        final UnidadeEnsino salva = new UnidadeEnsino();

        when(unidadeEnsinoPort.buscarPorCodigo("UE01")).thenReturn(Optional.of(existente));
        when(unidadeEnsinoPort.existePorCnpjExcetoCodigo("99999999000100", "UE01")).thenReturn(false);
        when(unidadeEnsinoPort.salvar(existente)).thenReturn(salva);

        final UnidadeEnsino resultado = interactor.execute("UE01", dados);

        assertSame(salva, resultado);

        final InOrder inOrder = inOrder(unidadeEnsinoPort);
        inOrder.verify(unidadeEnsinoPort).buscarPorCodigo("UE01");
        inOrder.verify(unidadeEnsinoPort).existePorCnpjExcetoCodigo("99999999000100", "UE01");
        inOrder.verify(unidadeEnsinoPort).salvar(existente);

        assertEquals("Novo Nome", existente.getNome());
        assertEquals("99999999000100", existente.getCnpj());
        assertEquals("novo@email.com", existente.getEmail());
        assertEquals("1133333333", existente.getTelefone());
        assertEquals("Rua Nova", existente.getEndereco());
        assertEquals("São Paulo", existente.getCidade());
        assertEquals("SP", existente.getUf());
        assertEquals("01000000", existente.getCep());
        assertFalse(existente.getAtivo());
    }

    @Test
    void execute_quandoNaoEncontrada_lancaIllegalArgumentException() {
        when(unidadeEnsinoPort.buscarPorCodigo("UE99")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> interactor.execute("UE99", novosDados("123", true)));

        verify(unidadeEnsinoPort).buscarPorCodigo("UE99");
        verify(unidadeEnsinoPort, never()).existePorCnpjExcetoCodigo(anyString(), anyString());
        verify(unidadeEnsinoPort, never()).salvar(any());
    }

    @Test
    void execute_quandoCnpjDuplicado_lancaExcecaoENaoSalva() {
        when(unidadeEnsinoPort.buscarPorCodigo("UE01")).thenReturn(Optional.of(unidadeExistente()));
        when(unidadeEnsinoPort.existePorCnpjExcetoCodigo("99999999000100", "UE01")).thenReturn(true);

        assertThrows(IllegalStateException.class,
                () -> interactor.execute("UE01", novosDados("99999999000100", true)));

        verify(unidadeEnsinoPort).existePorCnpjExcetoCodigo("99999999000100", "UE01");
        verify(unidadeEnsinoPort, never()).salvar(any());
    }

    private static UnidadeEnsino unidadeExistente() {
        final UnidadeEnsino unidade = new UnidadeEnsino();
        unidade.setId(1L);
        unidade.setCodigo("UE01");
        unidade.setNome("Antigo");
        unidade.setCnpj("11111111000111");
        unidade.setAtivo(Boolean.TRUE);
        return unidade;
    }

    private static UnidadeEnsino novosDados(final String cnpj, final Boolean ativo) {
        final UnidadeEnsino dados = new UnidadeEnsino();
        dados.setNome("Novo Nome");
        dados.setCnpj(cnpj);
        dados.setEmail("novo@email.com");
        dados.setTelefone("1133333333");
        dados.setEndereco("Rua Nova");
        dados.setCidade("São Paulo");
        dados.setUf("SP");
        dados.setCep("01000000");
        dados.setAtivo(ativo);
        return dados;
    }
}
