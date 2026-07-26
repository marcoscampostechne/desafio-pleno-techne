package br.com.techne.msbackend.application.usecases;

import br.com.techne.msbackend.domain.model.Turma;

public interface UpdateTurmaUseCase {

    Turma execute(String codigo, Turma dados);
}
