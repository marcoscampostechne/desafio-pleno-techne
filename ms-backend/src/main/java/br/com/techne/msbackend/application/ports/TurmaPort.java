package br.com.techne.msbackend.application.ports;

import java.util.Optional;

import br.com.techne.msbackend.application.model.PageResult;
import br.com.techne.msbackend.domain.model.Turma;

public interface TurmaPort {

    Turma salvar(Turma turma);

    Optional<Turma> buscarPorId(Long id);

    Optional<Turma> buscarPorCodigo(String codigo);

    PageResult<Turma> listarAtivas(int page, int size);

    boolean existePorCodigo(String codigo);
}
