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

import br.com.techne.msbackend.application.ports.AlunoPort;
import br.com.techne.msbackend.domain.model.Aluno;

@ExtendWith(MockitoExtension.class)
class ListAlunoInteractorTest {

    @Mock
    private AlunoPort alunoPort;

    @InjectMocks
    private ListAlunoInteractor interactor;

    @Test
    void execute_delegaListarAtivosAoPort() {
        final List<Aluno> ativos = List.of(new Aluno());
        when(alunoPort.listarAtivos()).thenReturn(ativos);

        final List<Aluno> resultado = interactor.execute();

        assertSame(ativos, resultado);
        verify(alunoPort).listarAtivos();
    }
}
