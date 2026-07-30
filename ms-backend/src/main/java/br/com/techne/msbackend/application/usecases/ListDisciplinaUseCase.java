package br.com.techne.msbackend.application.usecases;

import br.com.techne.msbackend.application.model.PageResult;
import br.com.techne.msbackend.domain.model.Disciplina;

public interface ListDisciplinaUseCase {

    PageResult<Disciplina> execute(String codigoCurso, int page, int size);
}
