package br.com.techne.msbackend.application.usecases;

import br.com.techne.msbackend.application.model.PageResult;
import br.com.techne.msbackend.domain.model.Aluno;

public interface ListAlunoUseCase {

    PageResult<Aluno> execute(int page, int size);
}
