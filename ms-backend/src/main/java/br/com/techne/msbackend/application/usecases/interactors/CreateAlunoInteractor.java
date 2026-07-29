package br.com.techne.msbackend.application.usecases.interactors;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import br.com.techne.msbackend.application.ports.AlunoPort;
import br.com.techne.msbackend.application.usecases.CreateAlunoUseCase;
import br.com.techne.msbackend.domain.model.Aluno;

@Component
public class CreateAlunoInteractor implements CreateAlunoUseCase {

    private final AlunoPort alunoPort;

    public CreateAlunoInteractor(final AlunoPort alunoPort) {
        this.alunoPort = alunoPort;
    }

    @Override
    @Transactional
    public Aluno execute(final Aluno aluno) {
        final String cpf = normalizarCpf(aluno.getCpf());
        if (alunoPort.existePorCpf(cpf)) {
            throw new IllegalStateException("Já existe aluno com o CPF informado");
        }
        if (alunoPort.existePorEmail(aluno.getEmail().trim().toLowerCase())) {
            throw new IllegalStateException("Já existe aluno com o e-mail informado");
        }

        aluno.setCpf(cpf);
        aluno.setEmail(aluno.getEmail().trim().toLowerCase());
        aluno.setNome(aluno.getNome().trim());
        aluno.setRegistroAcademico("");
        aluno.setAtivo(Boolean.TRUE);
        return alunoPort.salvar(aluno);
    }

    private static String normalizarCpf(final String cpf) {
        if (cpf == null) {
            throw new IllegalStateException("CPF é obrigatório");
        }
        final String digits = cpf.replaceAll("\\D", "");
        if (digits.length() != 11) {
            throw new IllegalStateException("CPF deve conter 11 dígitos");
        }
        return digits;
    }
}
