package br.com.techne.msbackend.application.ports;

import java.util.Optional;

import br.com.techne.msbackend.application.model.PageResult;
import br.com.techne.msbackend.domain.model.UnidadeEnsino;

public interface UnidadeEnsinoPort {

    UnidadeEnsino salvar(UnidadeEnsino unidadeEnsino);

    Optional<UnidadeEnsino> buscarPorId(Long id);

    Optional<UnidadeEnsino> buscarPorCodigo(String codigo);

    PageResult<UnidadeEnsino> listarAtivas(int page, int size);

    boolean existePorCodigo(String codigo);

    boolean existePorCnpj(String cnpj);

    boolean existePorCnpjExcetoCodigo(String cnpj, String codigo);
}
