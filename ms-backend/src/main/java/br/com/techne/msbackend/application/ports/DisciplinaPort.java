package br.com.techne.msbackend.application.ports;

import java.util.Optional;

import br.com.techne.msbackend.application.model.PageResult;
import br.com.techne.msbackend.domain.model.Disciplina;

public interface DisciplinaPort {

    Disciplina salvar(Disciplina disciplina);

    Optional<Disciplina> buscarPorCursoECodigo(Long idCurso, String codigo);

    PageResult<Disciplina> listarAtivas(int page, int size);

    PageResult<Disciplina> listarAtivasPorCurso(Long idCurso, int page, int size);

    boolean existePorCursoECodigo(Long idCurso, String codigo);
}
