package br.com.techne.msbackend.application.usecases;

import br.com.techne.msbackend.application.model.PageResult;
import br.com.techne.msbackend.domain.model.Curso;

public interface ListCursoUseCase {

    PageResult<Curso> execute(int page, int size);
}
