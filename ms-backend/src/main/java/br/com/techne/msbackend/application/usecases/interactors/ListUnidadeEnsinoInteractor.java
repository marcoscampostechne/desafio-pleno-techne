package br.com.techne.msbackend.application.usecases.interactors;

import java.util.List;

import org.springframework.stereotype.Component;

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
    public List<UnidadeEnsino> execute() {
        return unidadeEnsinoPort.listarAtivas();
    }
}
