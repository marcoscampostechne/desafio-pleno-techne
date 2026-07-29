package br.com.techne.msbackend.application.ports;

import java.util.List;
import java.util.Optional;

import br.com.techne.msbackend.domain.model.Matricula;

public interface MatriculaPort {

    Matricula salvar(Matricula matricula);

    Optional<Matricula> buscarPorId(Long id);

    List<Matricula> listarPorIdAluno(Long idAluno);

    List<Matricula> listarPorIdTurma(Long idTurma);

    List<Matricula> listarTodas();

    boolean existePorAlunoETurma(Long idAluno, Long idTurma);
}
