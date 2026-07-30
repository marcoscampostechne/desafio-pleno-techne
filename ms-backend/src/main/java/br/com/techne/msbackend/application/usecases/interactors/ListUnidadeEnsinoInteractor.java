package br.com.techne.msbackend.application.usecases.interactors;

import org.springframework.stereotype.Component;

import br.com.techne.msbackend.application.model.PageResult;
import br.com.techne.msbackend.application.ports.UnidadeEnsinoPort;
import br.com.techne.msbackend.application.usecases.ListUnidadeEnsinoUseCase;
import br.com.techne.msbackend.domain.model.UnidadeEnsino;

@Component
public class ListUnidadeEnsinoInteractor implements ListUnidadeEnsinoUseCase {

    private final UnidadeEnsinoPort unidadeEnsinoPort;

    public ListUnidadeEnsinoInteractor(final UnidadeEnsinoPort unidadeEnsinoPort) {
        this.unidadeEnsinoPort = unidadeEnsinoPort;
    }

    @Override
    public PageResult<UnidadeEnsino> execute(final int page, final int size) {
        return unidadeEnsinoPort.listarAtivas(page, size);
    }
}
