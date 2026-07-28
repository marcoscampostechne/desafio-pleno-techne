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

import br.com.techne.msbackend.application.ports.AlunoPort;
import br.com.techne.msbackend.domain.model.Aluno;

@ExtendWith(MockitoExtension.class)
class DeleteAlunoInteractorTest {

    @Mock
    private AlunoPort alunoPort;

    @InjectMocks
    private DeleteAlunoInteractor interactor;

    @Test
    void execute_quandoEncontrado_inativaESalva() {
        final Aluno existente = new Aluno();
        existente.setAtivo(Boolean.TRUE);
        when(alunoPort.buscarPorRegistroAcademico("RA001")).thenReturn(Optional.of(existente));

        interactor.execute("RA001");

        final InOrder inOrder = inOrder(alunoPort);
        inOrder.verify(alunoPort).buscarPorRegistroAcademico("RA001");
        inOrder.verify(alunoPort).salvar(existente);
        assertFalse(existente.getAtivo());
    }

    @Test
    void execute_quandoNaoEncontrado_lancaIllegalArgumentException() {
        when(alunoPort.buscarPorRegistroAcademico("RA999")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> interactor.execute("RA999"));

        verify(alunoPort).buscarPorRegistroAcademico("RA999");
        verify(alunoPort, never()).salvar(any());
    }
}
