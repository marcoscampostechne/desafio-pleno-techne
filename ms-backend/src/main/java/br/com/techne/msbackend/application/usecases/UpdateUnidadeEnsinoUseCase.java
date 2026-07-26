package br.com.techne.msbackend.application.usecases;

import br.com.techne.msbackend.domain.model.UnidadeEnsino;

public interface UpdateUnidadeEnsinoUseCase {

    UnidadeEnsino execute(String codigo, UnidadeEnsino dados);
}
