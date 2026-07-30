package br.com.techne.msbackend.application.usecases;

import br.com.techne.msbackend.application.model.PageResult;
import br.com.techne.msbackend.domain.model.UnidadeEnsino;

public interface ListUnidadeEnsinoUseCase {

    PageResult<UnidadeEnsino> execute(int page, int size);
}
