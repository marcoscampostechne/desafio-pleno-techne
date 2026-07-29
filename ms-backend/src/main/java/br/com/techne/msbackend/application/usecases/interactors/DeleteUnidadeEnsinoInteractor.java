package br.com.techne.msbackend.application.usecases.interactors;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import br.com.techne.msbackend.application.ports.UnidadeEnsinoPort;
import br.com.techne.msbackend.application.usecases.DeleteUnidadeEnsinoUseCase;
import br.com.techne.msbackend.domain.model.UnidadeEnsino;

@Component
public class DeleteUnidadeEnsinoInteractor implements DeleteUnidadeEnsinoUseCase {

    private final UnidadeEnsinoPort unidadeEnsinoPort;

    public DeleteUnidadeEnsinoInteractor(final UnidadeEnsinoPort unidadeEnsinoPort) {
        this.unidadeEnsinoPort = unidadeEnsinoPort;
    }

    @Override
    @Transactional
    public void execute(final String codigo) {
        final UnidadeEnsino existente = unidadeEnsinoPort.buscarPorCodigo(codigo)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Unidade de ensino não encontrada para o código: " + codigo));
        existente.setAtivo(Boolean.FALSE);
        unidadeEnsinoPort.salvar(existente);
    }
}
