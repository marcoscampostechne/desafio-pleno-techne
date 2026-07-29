package br.com.techne.msbackend.application.usecases.interactors;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import br.com.techne.msbackend.application.ports.UnidadeEnsinoPort;
import br.com.techne.msbackend.application.usecases.UpdateUnidadeEnsinoUseCase;
import br.com.techne.msbackend.domain.model.UnidadeEnsino;

@Component
public class UpdateUnidadeEnsinoInteractor implements UpdateUnidadeEnsinoUseCase {

    private final UnidadeEnsinoPort unidadeEnsinoPort;

    public UpdateUnidadeEnsinoInteractor(final UnidadeEnsinoPort unidadeEnsinoPort) {
        this.unidadeEnsinoPort = unidadeEnsinoPort;
    }

    @Override
    @Transactional
    public UnidadeEnsino execute(final String codigo, final UnidadeEnsino dados) {
        final UnidadeEnsino existente = unidadeEnsinoPort.buscarPorCodigo(codigo)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Unidade de ensino não encontrada para o código: " + codigo));

        if (dados.getCnpj() != null && !dados.getCnpj().isBlank()
                && unidadeEnsinoPort.existePorCnpjExcetoCodigo(dados.getCnpj(), codigo)) {
            throw new IllegalStateException(
                    "Já existe unidade de ensino com o CNPJ: " + dados.getCnpj());
        }

        existente.setNome(dados.getNome());
        existente.setCnpj(dados.getCnpj());
        existente.setEmail(dados.getEmail());
        existente.setTelefone(dados.getTelefone());
        existente.setEndereco(dados.getEndereco());
        existente.setCidade(dados.getCidade());
        existente.setUf(dados.getUf());
        existente.setCep(dados.getCep());
        if (dados.getAtivo() != null) {
            existente.setAtivo(dados.getAtivo());
        }
        return unidadeEnsinoPort.salvar(existente);
    }
}
