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
import br.com.techne.msbackend.application.ports.TurmaPort;
import br.com.techne.msbackend.domain.model.Turma;

@ExtendWith(MockitoExtension.class)
class ListTurmaInteractorTest {

    @Mock
    private TurmaPort turmaPort;

    @InjectMocks
    private ListTurmaInteractor interactor;

    @Test
    void execute_delegaListarAtivasAoPort() {
        final PageResult<Turma> page = new PageResult<>(List.of(new Turma()), 0, 10, 1);
        when(turmaPort.listarAtivas(0, 10)).thenReturn(page);

        final PageResult<Turma> resultado = interactor.execute(0, 10);

        assertSame(page, resultado);
        verify(turmaPort).listarAtivas(0, 10);
    }
}
