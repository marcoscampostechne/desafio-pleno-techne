package br.com.techne.msbackend.application.ports;

import java.util.List;
import java.util.Optional;

import br.com.techne.msbackend.domain.model.Curso;

public interface CursoPort {

    Curso salvar(Curso curso);

    Optional<Curso> buscarPorId(Long id);

    Optional<Curso> buscarPorCodigo(String codigo);

    List<Curso> listarAtivos();

    boolean existePorCodigo(String codigo);
}
