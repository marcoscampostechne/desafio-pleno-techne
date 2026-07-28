package br.com.techne.msbackend.application.usecases.interactors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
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

import br.com.techne.msbackend.application.ports.AlunoPort;
import br.com.techne.msbackend.domain.model.Aluno;

@ExtendWith(MockitoExtension.class)
class UpdateAlunoInteractorTest {

    @Mock
    private AlunoPort alunoPort;

    @InjectMocks
    private UpdateAlunoInteractor interactor;

    @Test
    void execute_quandoValido_atualizaExistenteESalva() {
        final Aluno existente = alunoExistente();
        final Aluno dados = novosDados("987.654.321-00", "  Novo Nome  ", "  NOVO@Email.COM  ", false);
        final Aluno salvo = new Aluno();

        when(alunoPort.buscarPorRegistroAcademico("RA001")).thenReturn(Optional.of(existente));
        when(alunoPort.existePorCpfDiferenteDoRegistro("98765432100", "RA001")).thenReturn(false);
        when(alunoPort.existePorEmailDiferenteDoRegistro("novo@email.com", "RA001")).thenReturn(false);
        when(alunoPort.salvar(existente)).thenReturn(salvo);

        final Aluno resultado = interactor.execute("RA001", dados);

        assertSame(salvo, resultado);

        final InOrder inOrder = inOrder(alunoPort);
        inOrder.verify(alunoPort).buscarPorRegistroAcademico("RA001");
        inOrder.verify(alunoPort).existePorCpfDiferenteDoRegistro("98765432100", "RA001");
        inOrder.verify(alunoPort).existePorEmailDiferenteDoRegistro("novo@email.com", "RA001");
        inOrder.verify(alunoPort).salvar(existente);

        assertEquals("Novo Nome", existente.getNome());
        assertEquals("novo@email.com", existente.getEmail());
        assertEquals("98765432100", existente.getCpf());
        assertEquals(LocalDate.of(1999, 5, 5), existente.getDataNascimento());
        assertEquals("11888888888", existente.getTelefone());
        assertFalse(existente.getAtivo());
    }

    @Test
    void execute_quandoNaoEncontrado_lancaIllegalArgumentException() {
        when(alunoPort.buscarPorRegistroAcademico("RA999")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> interactor.execute("RA999", novosDados(
                "12345678901", "Nome", "email@exemplo.com", true)));

        verify(alunoPort).buscarPorRegistroAcademico("RA999");
        verify(alunoPort, never()).existePorCpfDiferenteDoRegistro(anyString(), anyString());
        verify(alunoPort, never()).salvar(any());
    }

    @Test
    void execute_quandoCpfDuplicado_lancaExcecaoENaoSalva() {
        when(alunoPort.buscarPorRegistroAcademico("RA001")).thenReturn(Optional.of(alunoExistente()));
        when(alunoPort.existePorCpfDiferenteDoRegistro("98765432100", "RA001")).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> interactor.execute("RA001", novosDados(
                "98765432100", "Nome", "email@exemplo.com", true)));

        verify(alunoPort).existePorCpfDiferenteDoRegistro("98765432100", "RA001");
        verify(alunoPort, never()).existePorEmailDiferenteDoRegistro(anyString(), anyString());
        verify(alunoPort, never()).salvar(any());
    }

    @Test
    void execute_quandoEmailDuplicado_lancaExcecaoENaoSalva() {
        when(alunoPort.buscarPorRegistroAcademico("RA001")).thenReturn(Optional.of(alunoExistente()));
        when(alunoPort.existePorCpfDiferenteDoRegistro("98765432100", "RA001")).thenReturn(false);
        when(alunoPort.existePorEmailDiferenteDoRegistro("novo@email.com", "RA001")).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> interactor.execute("RA001", novosDados(
                "98765432100", "Nome", "novo@email.com", true)));

        final InOrder inOrder = inOrder(alunoPort);
        inOrder.verify(alunoPort).buscarPorRegistroAcademico("RA001");
        inOrder.verify(alunoPort).existePorCpfDiferenteDoRegistro("98765432100", "RA001");
        inOrder.verify(alunoPort).existePorEmailDiferenteDoRegistro("novo@email.com", "RA001");
        verify(alunoPort, never()).salvar(any());
    }

    private static Aluno alunoExistente() {
        final Aluno aluno = new Aluno();
        aluno.setId(1L);
        aluno.setRegistroAcademico("RA001");
        aluno.setNome("Antigo");
        aluno.setEmail("antigo@email.com");
        aluno.setCpf("12345678901");
        aluno.setAtivo(Boolean.TRUE);
        return aluno;
    }

    private static Aluno novosDados(final String cpf, final String nome, final String email, final Boolean ativo) {
        final Aluno dados = new Aluno();
        dados.setCpf(cpf);
        dados.setNome(nome);
        dados.setEmail(email);
        dados.setDataNascimento(LocalDate.of(1999, 5, 5));
        dados.setTelefone("11888888888");
        dados.setAtivo(ativo);
        return dados;
    }
}
