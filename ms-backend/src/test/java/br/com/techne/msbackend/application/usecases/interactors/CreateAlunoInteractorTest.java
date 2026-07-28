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

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.com.techne.msbackend.application.ports.AlunoPort;
import br.com.techne.msbackend.domain.model.Aluno;

@ExtendWith(MockitoExtension.class)
class CreateAlunoInteractorTest {

    @Mock
    private AlunoPort alunoPort;

    @InjectMocks
    private CreateAlunoInteractor interactor;

    @Test
    void execute_quandoCpfEEmailUnicos_normalizaDadosESalva() {
        final Aluno aluno = novoAluno("123.456.789-01", "  Nome Aluno  ", "  EMAIL@Exemplo.COM  ");
        final Aluno salvo = new Aluno();
        when(alunoPort.existePorCpf("12345678901")).thenReturn(false);
        when(alunoPort.existePorEmail("email@exemplo.com")).thenReturn(false);
        when(alunoPort.salvar(aluno)).thenReturn(salvo);

        final Aluno resultado = interactor.execute(aluno);

        assertSame(salvo, resultado);

        final InOrder inOrder = inOrder(alunoPort);
        inOrder.verify(alunoPort).existePorCpf("12345678901");
        inOrder.verify(alunoPort).existePorEmail("email@exemplo.com");
        inOrder.verify(alunoPort).salvar(aluno);

        assertEquals("12345678901", aluno.getCpf());
        assertEquals("email@exemplo.com", aluno.getEmail());
        assertEquals("Nome Aluno", aluno.getNome());
        assertEquals("", aluno.getRegistroAcademico());
        assertTrue(aluno.getAtivo());
    }

    @Test
    void execute_quandoCpfJaExiste_lancaExcecaoENaoSalva() {
        final Aluno aluno = novoAluno("12345678901", "Nome", "email@exemplo.com");
        when(alunoPort.existePorCpf("12345678901")).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> interactor.execute(aluno));

        verify(alunoPort).existePorCpf("12345678901");
        verify(alunoPort, never()).existePorEmail(any());
        verify(alunoPort, never()).salvar(any());
    }

    @Test
    void execute_quandoEmailJaExiste_lancaExcecaoENaoSalva() {
        final Aluno aluno = novoAluno("12345678901", "Nome", "email@exemplo.com");
        when(alunoPort.existePorCpf("12345678901")).thenReturn(false);
        when(alunoPort.existePorEmail("email@exemplo.com")).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> interactor.execute(aluno));

        final InOrder inOrder = inOrder(alunoPort);
        inOrder.verify(alunoPort).existePorCpf("12345678901");
        inOrder.verify(alunoPort).existePorEmail("email@exemplo.com");
        verify(alunoPort, never()).salvar(any());
    }

    @Test
    void execute_quandoCpfInvalido_lancaExcecaoENaoConsultaPort() {
        final Aluno aluno = novoAluno("123", "Nome", "email@exemplo.com");

        assertThrows(IllegalStateException.class, () -> interactor.execute(aluno));

        verify(alunoPort, never()).existePorCpf(any());
        verify(alunoPort, never()).existePorEmail(any());
        verify(alunoPort, never()).salvar(any());
    }

    private static Aluno novoAluno(final String cpf, final String nome, final String email) {
        final Aluno aluno = new Aluno();
        aluno.setCpf(cpf);
        aluno.setNome(nome);
        aluno.setEmail(email);
        aluno.setDataNascimento(LocalDate.of(2000, 1, 1));
        aluno.setTelefone("11999999999");
        return aluno;
    }
}
