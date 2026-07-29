package br.com.techne.msbackend.application.ports;

import java.util.List;
import java.util.Optional;

import br.com.techne.msbackend.domain.model.Turma;

public interface TurmaPort {

    Turma salvar(Turma turma);

    Optional<Turma> buscarPorId(Long id);

    Optional<Turma> buscarPorCodigo(String codigo);

    List<Turma> listarAtivas();

    boolean existePorCodigo(String codigo);
}
