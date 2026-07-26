package br.com.techne.msbackend.application.usecases;

import java.util.List;

import br.com.techne.msbackend.domain.model.Curso;

public interface ListCursoUseCase {

    List<Curso> execute();
}
