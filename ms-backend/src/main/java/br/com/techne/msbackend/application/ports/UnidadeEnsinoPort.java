package br.com.techne.msbackend.application.ports;

import java.util.List;
import java.util.Optional;

import br.com.techne.msbackend.domain.model.UnidadeEnsino;

public interface UnidadeEnsinoPort {

    UnidadeEnsino salvar(UnidadeEnsino unidadeEnsino);

    Optional<UnidadeEnsino> buscarPorId(Long id);

    Optional<UnidadeEnsino> buscarPorCodigo(String codigo);

    List<UnidadeEnsino> listarAtivas();

    boolean existePorCodigo(String codigo);

    boolean existePorCnpj(String cnpj);

    boolean existePorCnpjExcetoCodigo(String cnpj, String codigo);
}
