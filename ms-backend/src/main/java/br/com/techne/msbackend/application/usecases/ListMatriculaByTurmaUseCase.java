package br.com.techne.msbackend.application.usecases;

import java.util.List;

import br.com.techne.msbackend.domain.model.Matricula;

public interface ListMatriculaByTurmaUseCase {

    List<Matricula> execute(String codigoTurma);
}
