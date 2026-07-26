package br.com.techne.msbackend.application.usecases;

import br.com.techne.msbackend.domain.model.Turma;

public interface GetTurmaUseCase {

    Turma execute(String codigo);
}
