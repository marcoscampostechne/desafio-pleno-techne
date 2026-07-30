package br.com.techne.msbackend.application.usecases;

import br.com.techne.msbackend.application.model.PageResult;
import br.com.techne.msbackend.domain.model.Matricula;

public interface ListMatriculaUseCase {

    PageResult<Matricula> execute(int page, int size);
}
