package br.com.techne.msbackend.application.usecases;

import br.com.techne.msbackend.domain.model.Matricula;

public interface CreateMatriculaUseCase {

    Matricula execute(Matricula matricula);
}
