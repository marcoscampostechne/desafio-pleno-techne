package br.com.techne.msbackend.application.ports;

import java.util.List;
import java.util.Optional;

import br.com.techne.msbackend.domain.model.Disciplina;

public interface DisciplinaPort {

    Disciplina salvar(Disciplina disciplina);

    Optional<Disciplina> buscarPorCursoECodigo(Long idCurso, String codigo);

    List<Disciplina> listarAtivas();

    List<Disciplina> listarAtivasPorCurso(Long idCurso);

    boolean existePorCursoECodigo(Long idCurso, String codigo);
}
