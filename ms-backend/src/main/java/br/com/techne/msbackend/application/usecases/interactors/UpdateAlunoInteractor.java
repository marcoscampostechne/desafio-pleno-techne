package br.com.techne.msbackend.application.usecases.interactors;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import br.com.techne.msbackend.application.ports.AlunoPort;
import br.com.techne.msbackend.application.usecases.UpdateAlunoUseCase;
import br.com.techne.msbackend.domain.model.Aluno;

@Component
public class UpdateAlunoInteractor implements UpdateAlunoUseCase {

    private final AlunoPort alunoPort;

    public UpdateAlunoInteractor(final AlunoPort alunoPort) {
        this.alunoPort = alunoPort;
    }

    @Override
    @Transactional
    public Aluno execute(final String registroAcademico, final Aluno dados) {
        final Aluno existente = alunoPort.buscarPorRegistroAcademico(registroAcademico)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Aluno não encontrado para o registro acadêmico: " + registroAcademico));

        final String cpf = normalizarCpf(dados.getCpf());
        final String email = dados.getEmail().trim().toLowerCase();

        if (alunoPort.existePorCpfDiferenteDoRegistro(cpf, registroAcademico)) {
            throw new IllegalStateException("Já existe aluno com o CPF informado");
        }
        if (alunoPort.existePorEmailDiferenteDoRegistro(email, registroAcademico)) {
            throw new IllegalStateException("Já existe aluno com o e-mail informado");
        }

        existente.setNome(dados.getNome().trim());
        existente.setEmail(email);
        existente.setCpf(cpf);
        existente.setDataNascimento(dados.getDataNascimento());
        existente.setTelefone(dados.getTelefone());
        if (dados.getAtivo() != null) {
            existente.setAtivo(dados.getAtivo());
        }
        return alunoPort.salvar(existente);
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
