package br.com.techne.msbackend.application.usecases;

import br.com.techne.msbackend.domain.model.UnidadeEnsino;

public interface GetUnidadeEnsinoUseCase {

    UnidadeEnsino execute(String codigo);
}
