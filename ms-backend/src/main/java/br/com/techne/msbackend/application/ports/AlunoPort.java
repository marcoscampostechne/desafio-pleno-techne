package br.com.techne.msbackend.application.ports;

import java.util.Optional;

import br.com.techne.msbackend.domain.model.Aluno;

public interface AlunoPort {

    Aluno salvar(Aluno aluno);

    Optional<Aluno> buscarPorRegistroAcademico(String registroAcademico);
}
