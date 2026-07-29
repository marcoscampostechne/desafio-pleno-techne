package br.com.techne.msbackend.application.usecases;

import br.com.techne.msbackend.domain.model.Matricula;

public interface CancelMatriculaUseCase {

    Matricula execute(Long id);
}
