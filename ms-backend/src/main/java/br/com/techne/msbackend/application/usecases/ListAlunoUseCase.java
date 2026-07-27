package br.com.techne.msbackend.application.usecases;

import java.util.List;

import br.com.techne.msbackend.domain.model.Aluno;

public interface ListAlunoUseCase {

    List<Aluno> execute();
}
