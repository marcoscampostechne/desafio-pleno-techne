package br.com.techne.msbackend.application.usecases;

import br.com.techne.msbackend.application.model.PageResult;
import br.com.techne.msbackend.domain.model.Matricula;

public interface ListMatriculaByAlunoUseCase {

    PageResult<Matricula> execute(String registroAcademico, int page, int size);
}
