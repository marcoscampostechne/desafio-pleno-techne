package br.com.techne.msbackend.application.usecases;

import br.com.techne.msbackend.application.model.PageResult;
import br.com.techne.msbackend.domain.model.Matricula;

public interface ListMatriculaByTurmaUseCase {

    PageResult<Matricula> execute(String codigoTurma, int page, int size);
}
