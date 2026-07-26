package br.com.techne.msbackend.application.usecases;

import br.com.techne.msbackend.domain.model.Curso;

public interface CreateCursoUseCase {

    Curso execute(Curso curso);
}
