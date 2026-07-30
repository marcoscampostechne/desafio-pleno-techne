package br.com.techne.msbackend.application.usecases;

import br.com.techne.msbackend.application.model.PageResult;
import br.com.techne.msbackend.domain.model.Turma;

public interface ListTurmaUseCase {

    PageResult<Turma> execute(int page, int size);
}
