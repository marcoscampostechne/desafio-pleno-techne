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

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.com.techne.msbackend.application.ports.CursoPort;
import br.com.techne.msbackend.application.ports.TurmaPort;
import br.com.techne.msbackend.domain.model.Curso;
import br.com.techne.msbackend.domain.model.Turma;

@ExtendWith(MockitoExtension.class)
class UpdateTurmaInteractorTest {

    @Mock
    private TurmaPort turmaPort;

    @Mock
    private CursoPort cursoPort;

    @InjectMocks
    private UpdateTurmaInteractor interactor;

    @Test
    void execute_quandoValido_atualizaExistenteESalva() {
        final Turma existente = turmaExistente();
        final Turma dados = novosDados("CUR02", "matutino", false);
        final Curso curso = cursoAtivo(9L, "CUR02");
        final Turma salva = new Turma();

        when(turmaPort.buscarPorCodigo("TUR01")).thenReturn(Optional.of(existente));
        when(cursoPort.buscarPorCodigo("CUR02")).thenReturn(Optional.of(curso));
        when(turmaPort.salvar(existente)).thenReturn(salva);

        final Turma resultado = interactor.execute("TUR01", dados);

        assertSame(salva, resultado);

        final InOrder inOrder = inOrder(turmaPort, cursoPort);
        inOrder.verify(turmaPort).buscarPorCodigo("TUR01");
        inOrder.verify(cursoPort).buscarPorCodigo("CUR02");
        inOrder.verify(turmaPort).salvar(existente);

        assertEquals(9L, existente.getIdCurso());
        assertEquals("CUR02", existente.getCodigoCurso());
        assertEquals("Turma B", existente.getNome());
        assertEquals(2027, existente.getAnoLetivo());
        assertEquals(2, existente.getSemestre());
        assertEquals("MATUTINO", existente.getTurno());
        assertEquals(30, existente.getVagas());
        assertEquals(LocalDate.of(2027, 1, 10), existente.getDataInicio());
        assertEquals(LocalDate.of(2027, 6, 20), existente.getDataFim());
        assertFalse(existente.getAtivo());
    }

    @Test
    void execute_quandoTurmaNaoEncontrada_lancaIllegalArgumentException() {
        when(turmaPort.buscarPorCodigo("TUR99")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> interactor.execute("TUR99", novosDados("CUR01", "NOTURNO", true)));

        verify(turmaPort).buscarPorCodigo("TUR99");
        verify(cursoPort, never()).buscarPorCodigo(any());
        verify(turmaPort, never()).salvar(any());
    }

    @Test
    void execute_quandoRegrasInvalidas_lancaExcecaoAntesDeBuscarCurso() {
        final Turma dados = novosDados("CUR01", "NOTURNO", true);
        dados.setSemestre(3);
        when(turmaPort.buscarPorCodigo("TUR01")).thenReturn(Optional.of(turmaExistente()));

        assertThrows(IllegalStateException.class, () -> interactor.execute("TUR01", dados));

        verify(cursoPort, never()).buscarPorCodigo(any());
        verify(turmaPort, never()).salvar(any());
    }

    @Test
    void execute_quandoCursoNaoEncontrado_lancaExcecaoENaoSalva() {
        when(turmaPort.buscarPorCodigo("TUR01")).thenReturn(Optional.of(turmaExistente()));
        when(cursoPort.buscarPorCodigo("CUR99")).thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class,
                () -> interactor.execute("TUR01", novosDados("CUR99", "NOTURNO", true)));

        verify(cursoPort).buscarPorCodigo("CUR99");
        verify(turmaPort, never()).salvar(any());
    }

    @Test
    void execute_quandoCursoInativo_lancaExcecaoENaoSalva() {
        final Curso curso = cursoAtivo(9L, "CUR02");
        curso.setAtivo(Boolean.FALSE);
        when(turmaPort.buscarPorCodigo("TUR01")).thenReturn(Optional.of(turmaExistente()));
        when(cursoPort.buscarPorCodigo("CUR02")).thenReturn(Optional.of(curso));

        assertThrows(IllegalStateException.class,
                () -> interactor.execute("TUR01", novosDados("CUR02", "NOTURNO", true)));

        verify(cursoPort).buscarPorCodigo("CUR02");
        verify(turmaPort, never()).salvar(any());
    }

    private static Turma turmaExistente() {
        final Turma turma = new Turma();
        turma.setId(1L);
        turma.setCodigo("TUR01");
        turma.setCodigoCurso("CUR01");
        turma.setIdCurso(7L);
        turma.setNome("Antiga");
        turma.setAtivo(Boolean.TRUE);
        return turma;
    }

    private static Turma novosDados(final String codigoCurso, final String turno, final Boolean ativo) {
        final Turma dados = new Turma();
        dados.setCodigoCurso(codigoCurso);
        dados.setNome("Turma B");
        dados.setAnoLetivo(2027);
        dados.setSemestre(2);
        dados.setTurno(turno);
        dados.setVagas(30);
        dados.setDataInicio(LocalDate.of(2027, 1, 10));
        dados.setDataFim(LocalDate.of(2027, 6, 20));
        dados.setAtivo(ativo);
        return dados;
    }

    private static Curso cursoAtivo(final Long id, final String codigo) {
        final Curso curso = new Curso();
        curso.setId(id);
        curso.setCodigo(codigo);
        curso.setAtivo(Boolean.TRUE);
        return curso;
    }
}
