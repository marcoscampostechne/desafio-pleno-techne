package br.com.techne.msbackend.application.usecases;

import br.com.techne.msbackend.domain.model.Aluno;

public interface UpdateAlunoUseCase {

    Aluno execute(String registroAcademico, Aluno dados);
}
