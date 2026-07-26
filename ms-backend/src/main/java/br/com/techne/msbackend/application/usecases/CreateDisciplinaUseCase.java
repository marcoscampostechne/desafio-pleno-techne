package br.com.techne.msbackend.application.usecases;

import br.com.techne.msbackend.domain.model.Disciplina;

public interface CreateDisciplinaUseCase {

    Disciplina execute(Disciplina disciplina);
}
