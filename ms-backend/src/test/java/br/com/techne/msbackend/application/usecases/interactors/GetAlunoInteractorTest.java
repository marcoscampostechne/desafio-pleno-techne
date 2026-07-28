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

import br.com.techne.msbackend.application.ports.AlunoPort;
import br.com.techne.msbackend.domain.model.Aluno;

@ExtendWith(MockitoExtension.class)
class GetAlunoInteractorTest {

    @Mock
    private AlunoPort alunoPort;

    @InjectMocks
    private GetAlunoInteractor interactor;

    @Test
    void execute_quandoEncontrado_retornaAlunoDoPort() {
        final Aluno aluno = new Aluno();
        when(alunoPort.buscarPorRegistroAcademico("RA001")).thenReturn(Optional.of(aluno));

        final Aluno resultado = interactor.execute("RA001");

        assertSame(aluno, resultado);
        verify(alunoPort).buscarPorRegistroAcademico("RA001");
    }

    @Test
    void execute_quandoNaoEncontrado_lancaIllegalArgumentException() {
        when(alunoPort.buscarPorRegistroAcademico("RA999")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> interactor.execute("RA999"));

        verify(alunoPort).buscarPorRegistroAcademico("RA999");
    }
}
