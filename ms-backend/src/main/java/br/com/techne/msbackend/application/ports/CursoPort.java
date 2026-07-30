package br.com.techne.msbackend.application.ports;

import java.util.Optional;

import br.com.techne.msbackend.application.model.PageResult;
import br.com.techne.msbackend.domain.model.Curso;

public interface CursoPort {

    Curso salvar(Curso curso);

    Optional<Curso> buscarPorId(Long id);

    Optional<Curso> buscarPorCodigo(String codigo);

    PageResult<Curso> listarAtivos(int page, int size);

    boolean existePorCodigo(String codigo);
}
