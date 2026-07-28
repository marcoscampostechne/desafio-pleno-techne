package br.com.techne.msbackend.application.usecases.interactors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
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
class CreateCursoInteractorTest {

    @Mock
    private CursoPort cursoPort;

    @Mock
    private UnidadeEnsinoPort unidadeEnsinoPort;

    @InjectMocks
    private CreateCursoInteractor interactor;

    @Test
    void execute_quandoValido_resolveUnidadeNormalizaModalidadeESalva() {
        final Curso curso = novoCurso("CUR01", "UE01", "presencial");
        final UnidadeEnsino unidade = unidadeAtiva(10L, "UE01");
        final Curso salvo = new Curso();

        when(cursoPort.existePorCodigo("CUR01")).thenReturn(false);
        when(unidadeEnsinoPort.buscarPorCodigo("UE01")).thenReturn(Optional.of(unidade));
        when(cursoPort.salvar(curso)).thenReturn(salvo);

        final Curso resultado = interactor.execute(curso);

        assertSame(salvo, resultado);
        assertEquals(10L, curso.getIdUnidadeEnsino());
        assertEquals("PRESENCIAL", curso.getModalidade());
        assertTrue(curso.getAtivo());

        final InOrder inOrder = inOrder(cursoPort, unidadeEnsinoPort);
        inOrder.verify(cursoPort).existePorCodigo("CUR01");
        inOrder.verify(unidadeEnsinoPort).buscarPorCodigo("UE01");
        inOrder.verify(cursoPort).salvar(curso);
    }

    @Test
    void execute_quandoCodigoJaExiste_lancaExcecaoENaoConsultaUnidade() {
        final Curso curso = novoCurso("CUR01", "UE01", "PRESENCIAL");
        when(cursoPort.existePorCodigo("CUR01")).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> interactor.execute(curso));

        verify(cursoPort).existePorCodigo("CUR01");
        verify(unidadeEnsinoPort, never()).buscarPorCodigo(any());
        verify(cursoPort, never()).salvar(any());
    }

    @Test
    void execute_quandoUnidadeNaoEncontrada_lancaExcecaoENaoSalva() {
        final Curso curso = novoCurso("CUR01", "UE99", "PRESENCIAL");
        when(cursoPort.existePorCodigo("CUR01")).thenReturn(false);
        when(unidadeEnsinoPort.buscarPorCodigo("UE99")).thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class, () -> interactor.execute(curso));

        verify(unidadeEnsinoPort).buscarPorCodigo("UE99");
        verify(cursoPort, never()).salvar(any());
    }

    @Test
    void execute_quandoUnidadeInativa_lancaExcecaoENaoSalva() {
        final Curso curso = novoCurso("CUR01", "UE01", "PRESENCIAL");
        final UnidadeEnsino unidade = unidadeAtiva(10L, "UE01");
        unidade.setAtivo(Boolean.FALSE);
        when(cursoPort.existePorCodigo("CUR01")).thenReturn(false);
        when(unidadeEnsinoPort.buscarPorCodigo("UE01")).thenReturn(Optional.of(unidade));

        assertThrows(IllegalStateException.class, () -> interactor.execute(curso));

        verify(unidadeEnsinoPort).buscarPorCodigo("UE01");
        verify(cursoPort, never()).salvar(any());
    }

    private static Curso novoCurso(final String codigo, final String codigoUnidade, final String modalidade) {
        final Curso curso = new Curso();
        curso.setCodigo(codigo);
        curso.setCodigoUnidade(codigoUnidade);
        curso.setNome("Engenharia");
        curso.setModalidade(modalidade);
        curso.setCargaHoraria(3600);
        return curso;
    }

    private static UnidadeEnsino unidadeAtiva(final Long id, final String codigo) {
        final UnidadeEnsino unidade = new UnidadeEnsino();
        unidade.setId(id);
        unidade.setCodigo(codigo);
        unidade.setAtivo(Boolean.TRUE);
        return unidade;
    }
}
