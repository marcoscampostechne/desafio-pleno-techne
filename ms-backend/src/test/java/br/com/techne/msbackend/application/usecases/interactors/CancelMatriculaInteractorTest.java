package br.com.techne.msbackend.application.usecases.interactors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.com.techne.msbackend.application.ports.MatriculaPort;
import br.com.techne.msbackend.application.ports.TurmaPort;
import br.com.techne.msbackend.domain.model.Matricula;
import br.com.techne.msbackend.domain.model.StatusMatricula;
import br.com.techne.msbackend.domain.model.Turma;

@ExtendWith(MockitoExtension.class)
class CancelMatriculaInteractorTest {

    @Mock
    private MatriculaPort matriculaPort;

    @Mock
    private TurmaPort turmaPort;

    @InjectMocks
    private CancelMatriculaInteractor interactor;

    @Test
    void execute_quandoConfirmada_cancelaELiberaVaga() {
        final Matricula matricula = matricula(1L, 30L, StatusMatricula.CONFIRMADA.name());
        final Turma turma = turma(30L, 4);
        final Matricula cancelada = matricula(1L, 30L, StatusMatricula.CANCELADA.name());

        when(matriculaPort.buscarPorId(1L)).thenReturn(Optional.of(matricula));
        when(turmaPort.buscarPorId(30L)).thenReturn(Optional.of(turma));
        when(matriculaPort.salvar(matricula)).thenReturn(cancelada);

        final Matricula resultado = interactor.execute(1L);

        assertSame(cancelada, resultado);
        assertEquals(5, turma.getVagas());
        assertEquals(StatusMatricula.CANCELADA.name(), matricula.getStatus());
        verify(turmaPort).salvar(turma);
        verify(matriculaPort).salvar(matricula);
    }

    @Test
    void execute_quandoPendente_cancelaELiberaVaga() {
        final Matricula matricula = matricula(1L, 30L, StatusMatricula.PENDENTE.name());
        final Turma turma = turma(30L, 4);
        final Matricula cancelada = matricula(1L, 30L, StatusMatricula.CANCELADA.name());

        when(matriculaPort.buscarPorId(1L)).thenReturn(Optional.of(matricula));
        when(turmaPort.buscarPorId(30L)).thenReturn(Optional.of(turma));
        when(matriculaPort.salvar(matricula)).thenReturn(cancelada);

        final Matricula resultado = interactor.execute(1L);

        assertSame(cancelada, resultado);
        assertEquals(5, turma.getVagas());
        assertEquals(StatusMatricula.CANCELADA.name(), matricula.getStatus());
        verify(turmaPort).salvar(turma);
        verify(matriculaPort).salvar(matricula);
    }

    @Test
    void execute_quandoJaCancelada_lancaExcecao() {
        final Matricula matricula = matricula(1L, 30L, StatusMatricula.CANCELADA.name());
        when(matriculaPort.buscarPorId(1L)).thenReturn(Optional.of(matricula));

        assertThrows(IllegalStateException.class, () -> interactor.execute(1L));
        verify(turmaPort, never()).salvar(any());
        verify(matriculaPort, never()).salvar(any());
    }

    @Test
    void execute_quandoNaoEncontrada_lancaExcecao() {
        when(matriculaPort.buscarPorId(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> interactor.execute(99L));
    }

    private static Matricula matricula(final Long id, final Long idTurma, final String status) {
        final Matricula matricula = new Matricula();
        matricula.setId(id);
        matricula.setIdTurma(idTurma);
        matricula.setStatus(status);
        return matricula;
    }

    private static Turma turma(final Long id, final Integer vagas) {
        final Turma turma = new Turma();
        turma.setId(id);
        turma.setCodigo("ADS-SP-2026-1A");
        turma.setVagas(vagas);
        turma.setAtivo(Boolean.TRUE);
        return turma;
    }
}
