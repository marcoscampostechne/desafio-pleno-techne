package br.com.techne.msbackend.application.usecases.interactors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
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

import br.com.techne.msbackend.application.ports.CursoPort;
import br.com.techne.msbackend.application.ports.DisciplinaPort;
import br.com.techne.msbackend.domain.model.Curso;
import br.com.techne.msbackend.domain.model.Disciplina;

@ExtendWith(MockitoExtension.class)
class UpdateDisciplinaInteractorTest {

    @Mock
    private DisciplinaPort disciplinaPort;

    @Mock
    private CursoPort cursoPort;

    @InjectMocks
    private UpdateDisciplinaInteractor interactor;

    @Test
    void execute_quandoValido_atualizaExistenteESalva() {
        final Curso curso = new Curso();
        curso.setId(5L);
        final Disciplina existente = disciplinaExistente();
        final Disciplina dados = novosDados(false);
        final Disciplina salva = new Disciplina();

        when(cursoPort.buscarPorCodigo("CUR01")).thenReturn(Optional.of(curso));
        when(disciplinaPort.buscarPorCursoECodigo(5L, "DISC01")).thenReturn(Optional.of(existente));
        when(disciplinaPort.salvar(existente)).thenReturn(salva);

        final Disciplina resultado = interactor.execute("CUR01", "DISC01", dados);

        assertSame(salva, resultado);

        final InOrder inOrder = inOrder(cursoPort, disciplinaPort);
        inOrder.verify(cursoPort).buscarPorCodigo("CUR01");
        inOrder.verify(disciplinaPort).buscarPorCursoECodigo(5L, "DISC01");
        inOrder.verify(disciplinaPort).salvar(existente);

        assertEquals("Álgebra", existente.getNome());
        assertEquals(60, existente.getCargaHoraria());
        assertEquals(2, existente.getPeriodo());
        assertFalse(existente.getAtivo());
    }

    @Test
    void execute_quandoCursoNaoEncontrado_lancaIllegalArgumentException() {
        when(cursoPort.buscarPorCodigo("CUR99")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> interactor.execute("CUR99", "DISC01", novosDados(true)));

        verify(cursoPort).buscarPorCodigo("CUR99");
        verify(disciplinaPort, never()).buscarPorCursoECodigo(anyLong(), anyString());
        verify(disciplinaPort, never()).salvar(any());
    }

    @Test
    void execute_quandoDisciplinaNaoEncontrada_lancaIllegalArgumentException() {
        final Curso curso = new Curso();
        curso.setId(5L);
        when(cursoPort.buscarPorCodigo("CUR01")).thenReturn(Optional.of(curso));
        when(disciplinaPort.buscarPorCursoECodigo(5L, "DISC99")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> interactor.execute("CUR01", "DISC99", novosDados(true)));

        verify(disciplinaPort).buscarPorCursoECodigo(5L, "DISC99");
        verify(disciplinaPort, never()).salvar(any());
    }

    private static Disciplina disciplinaExistente() {
        final Disciplina disciplina = new Disciplina();
        disciplina.setId(1L);
        disciplina.setCodigo("DISC01");
        disciplina.setNome("Antiga");
        disciplina.setAtivo(Boolean.TRUE);
        return disciplina;
    }

    private static Disciplina novosDados(final Boolean ativo) {
        final Disciplina dados = new Disciplina();
        dados.setNome("Álgebra");
        dados.setCargaHoraria(60);
        dados.setPeriodo(2);
        dados.setAtivo(ativo);
        return dados;
    }
}
