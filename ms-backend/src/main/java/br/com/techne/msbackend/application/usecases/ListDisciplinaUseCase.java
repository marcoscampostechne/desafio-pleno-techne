package br.com.techne.msbackend.application.usecases;

import java.util.List;

import br.com.techne.msbackend.domain.model.Disciplina;

public interface ListDisciplinaUseCase {

    List<Disciplina> execute(String codigoCurso);
}
