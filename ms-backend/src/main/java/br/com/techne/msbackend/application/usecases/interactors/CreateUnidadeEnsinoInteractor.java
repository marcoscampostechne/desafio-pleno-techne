package br.com.techne.msbackend.application.usecases.interactors;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import br.com.techne.msbackend.application.ports.UnidadeEnsinoPort;
import br.com.techne.msbackend.application.usecases.CreateUnidadeEnsinoUseCase;
import br.com.techne.msbackend.domain.model.UnidadeEnsino;

@Component
public class CreateUnidadeEnsinoInteractor implements CreateUnidadeEnsinoUseCase {

    private final UnidadeEnsinoPort unidadeEnsinoPort;

    public CreateUnidadeEnsinoInteractor(final UnidadeEnsinoPort unidadeEnsinoPort) {
        this.unidadeEnsinoPort = unidadeEnsinoPort;
    }

    @Override
    @Transactional
    public UnidadeEnsino execute(final UnidadeEnsino unidadeEnsino) {
        if (unidadeEnsinoPort.existePorCodigo(unidadeEnsino.getCodigo())) {
            throw new IllegalStateException(
                    "Já existe unidade de ensino com o código: " + unidadeEnsino.getCodigo());
        }
        if (unidadeEnsino.getCnpj() != null && !unidadeEnsino.getCnpj().isBlank()
                && unidadeEnsinoPort.existePorCnpj(unidadeEnsino.getCnpj())) {
            throw new IllegalStateException(
                    "Já existe unidade de ensino com o CNPJ: " + unidadeEnsino.getCnpj());
        }
        unidadeEnsino.setAtivo(Boolean.TRUE);
        return unidadeEnsinoPort.salvar(unidadeEnsino);
    }
}
