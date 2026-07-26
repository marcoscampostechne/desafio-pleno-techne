package br.com.techne.msbackend.application.usecases;

import br.com.techne.msbackend.domain.model.Disciplina;

public interface GetDisciplinaUseCase {

    Disciplina execute(String codigoCurso, String codigoDisciplina);
}
