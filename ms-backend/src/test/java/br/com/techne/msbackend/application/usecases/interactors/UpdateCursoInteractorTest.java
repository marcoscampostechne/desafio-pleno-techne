package br.com.techne.msbackend.application.usecases.interactors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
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

import br.com.techne.msbackend.application.ports.CursoPort;
import br.com.techne.msbackend.application.ports.UnidadeEnsinoPort;
import br.com.techne.msbackend.domain.model.Curso;
import br.com.techne.msbackend.domain.model.UnidadeEnsino;

@ExtendWith(MockitoExtension.class)
class UpdateCursoInteractorTest {

    @Mock
    private CursoPort cursoPort;

    @Mock
    private UnidadeEnsinoPort unidadeEnsinoPort;

    @InjectMocks
    private UpdateCursoInteractor interactor;

    @Test
    void execute_quandoValido_atualizaExistenteESalva() {
        final Curso existente = cursoExistente();
        final Curso dados = novosDados("UE02", "ead", false);
        final UnidadeEnsino unidade = unidadeAtiva(20L, "UE02");
        final Curso salvo = new Curso();

        when(cursoPort.buscarPorCodigo("CUR01")).thenReturn(Optional.of(existente));
        when(unidadeEnsinoPort.buscarPorCodigo("UE02")).thenReturn(Optional.of(unidade));
        when(cursoPort.salvar(existente)).thenReturn(salvo);

        final Curso resultado = interactor.execute("CUR01", dados);

        assertSame(salvo, resultado);

        final InOrder inOrder = inOrder(cursoPort, unidadeEnsinoPort);
        inOrder.verify(cursoPort).buscarPorCodigo("CUR01");
        inOrder.verify(unidadeEnsinoPort).buscarPorCodigo("UE02");
        inOrder.verify(cursoPort).salvar(existente);

        assertEquals(20L, existente.getIdUnidadeEnsino());
        assertEquals("UE02", existente.getCodigoUnidade());
        assertEquals("Novo Curso", existente.getNome());
        assertEquals("Desc", existente.getDescricao());
        assertEquals(4000, existente.getCargaHoraria());
        assertEquals("EAD", existente.getModalidade());
        assertFalse(existente.getAtivo());
    }

    @Test
    void execute_quandoCursoNaoEncontrado_lancaIllegalArgumentException() {
        when(cursoPort.buscarPorCodigo("CUR99")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> interactor.execute("CUR99", novosDados("UE01", "PRESENCIAL", true)));

        verify(cursoPort).buscarPorCodigo("CUR99");
        verify(unidadeEnsinoPort, never()).buscarPorCodigo(any());
        verify(cursoPort, never()).salvar(any());
    }

    @Test
    void execute_quandoUnidadeNaoEncontrada_lancaExcecaoENaoSalva() {
        when(cursoPort.buscarPorCodigo("CUR01")).thenReturn(Optional.of(cursoExistente()));
        when(unidadeEnsinoPort.buscarPorCodigo("UE99")).thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class,
                () -> interactor.execute("CUR01", novosDados("UE99", "PRESENCIAL", true)));

        verify(unidadeEnsinoPort).buscarPorCodigo("UE99");
        verify(cursoPort, never()).salvar(any());
    }

    @Test
    void execute_quandoUnidadeInativa_lancaExcecaoENaoSalva() {
        final UnidadeEnsino unidade = unidadeAtiva(20L, "UE02");
        unidade.setAtivo(Boolean.FALSE);
        when(cursoPort.buscarPorCodigo("CUR01")).thenReturn(Optional.of(cursoExistente()));
        when(unidadeEnsinoPort.buscarPorCodigo("UE02")).thenReturn(Optional.of(unidade));

        assertThrows(IllegalStateException.class,
                () -> interactor.execute("CUR01", novosDados("UE02", "PRESENCIAL", true)));

        verify(unidadeEnsinoPort).buscarPorCodigo("UE02");
        verify(cursoPort, never()).salvar(any());
    }

    private static Curso cursoExistente() {
        final Curso curso = new Curso();
        curso.setId(1L);
        curso.setCodigo("CUR01");
        curso.setCodigoUnidade("UE01");
        curso.setIdUnidadeEnsino(10L);
        curso.setNome("Antigo");
        curso.setModalidade("PRESENCIAL");
        curso.setAtivo(Boolean.TRUE);
        return curso;
    }

    private static Curso novosDados(final String codigoUnidade, final String modalidade, final Boolean ativo) {
        final Curso dados = new Curso();
        dados.setCodigoUnidade(codigoUnidade);
        dados.setNome("Novo Curso");
        dados.setDescricao("Desc");
        dados.setCargaHoraria(4000);
        dados.setModalidade(modalidade);
        dados.setAtivo(ativo);
        return dados;
    }

    private static UnidadeEnsino unidadeAtiva(final Long id, final String codigo) {
        final UnidadeEnsino unidade = new UnidadeEnsino();
        unidade.setId(id);
        unidade.setCodigo(codigo);
        unidade.setAtivo(Boolean.TRUE);
        return unidade;
    }
}
