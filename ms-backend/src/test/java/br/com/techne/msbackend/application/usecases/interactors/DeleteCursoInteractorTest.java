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

import br.com.techne.msbackend.application.ports.CursoPort;
import br.com.techne.msbackend.domain.model.Curso;

@ExtendWith(MockitoExtension.class)
class DeleteCursoInteractorTest {

    @Mock
    private CursoPort cursoPort;

    @InjectMocks
    private DeleteCursoInteractor interactor;

    @Test
    void execute_quandoEncontrado_inativaESalva() {
        final Curso existente = new Curso();
        existente.setAtivo(Boolean.TRUE);
        when(cursoPort.buscarPorCodigo("CUR01")).thenReturn(Optional.of(existente));

        interactor.execute("CUR01");

        final InOrder inOrder = inOrder(cursoPort);
        inOrder.verify(cursoPort).buscarPorCodigo("CUR01");
        inOrder.verify(cursoPort).salvar(existente);
        assertFalse(existente.getAtivo());
    }

    @Test
    void execute_quandoNaoEncontrado_lancaIllegalArgumentException() {
        when(cursoPort.buscarPorCodigo("CUR99")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> interactor.execute("CUR99"));

        verify(cursoPort).buscarPorCodigo("CUR99");
        verify(cursoPort, never()).salvar(any());
    }
}
