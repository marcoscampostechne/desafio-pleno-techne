package br.com.techne.msbackend.application.usecases;

import br.com.techne.msbackend.domain.model.Aluno;

public interface CreateAlunoUseCase {

    Aluno execute(Aluno aluno);
}
