package br.com.techne.msbackend.application.usecases;

import br.com.techne.msbackend.domain.model.Curso;

public interface UpdateCursoUseCase {

    Curso execute(String codigo, Curso dados);
}
