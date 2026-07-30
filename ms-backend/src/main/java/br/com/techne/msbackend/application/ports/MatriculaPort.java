package br.com.techne.msbackend.application.ports;

import java.util.Optional;

import br.com.techne.msbackend.application.model.PageResult;
import br.com.techne.msbackend.domain.model.Matricula;

public interface MatriculaPort {

    Matricula salvar(Matricula matricula);

    Optional<Matricula> buscarPorId(Long id);

    PageResult<Matricula> listarPorIdAluno(Long idAluno, int page, int size);

    PageResult<Matricula> listarPorIdTurma(Long idTurma, int page, int size);

    PageResult<Matricula> listarTodas(int page, int size);

    boolean existePorAlunoETurma(Long idAluno, Long idTurma);
}
