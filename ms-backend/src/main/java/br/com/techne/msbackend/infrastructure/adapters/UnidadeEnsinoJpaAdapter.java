package br.com.techne.msbackend.infrastructure.adapters;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import br.com.techne.msbackend.application.ports.UnidadeEnsinoPort;
import br.com.techne.msbackend.domain.model.UnidadeEnsino;
import br.com.techne.msbackend.infrastructure.mapper.UnidadeEnsinoMapper;
import br.com.techne.msbackend.infrastructure.persistence.entity.UnidadeEnsinoEntity;
import br.com.techne.msbackend.infrastructure.persistence.repository.UnidadeEnsinoJpaRepository;

@Component
public class UnidadeEnsinoJpaAdapter implements UnidadeEnsinoPort {

    private final UnidadeEnsinoJpaRepository repository;
    private final UnidadeEnsinoMapper mapper;

    public UnidadeEnsinoJpaAdapter(final UnidadeEnsinoJpaRepository repository, final UnidadeEnsinoMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public UnidadeEnsino salvar(final UnidadeEnsino unidadeEnsino) {
        if (unidadeEnsino.getId() != null) {
            final UnidadeEnsinoEntity existing = repository.findById(unidadeEnsino.getId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Unidade de ensino não encontrada para o id: " + unidadeEnsino.getId()));
            mapper.updateEntity(existing, unidadeEnsino);
            return mapper.toDomain(repository.save(existing));
        }
        return mapper.toDomain(repository.save(mapper.toEntity(unidadeEnsino)));
    }

    @Override
    public Optional<UnidadeEnsino> buscarPorId(final Long id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<UnidadeEnsino> buscarPorCodigo(final String codigo) {
        return repository.findByCodigo(codigo).map(mapper::toDomain);
    }

    @Override
    public List<UnidadeEnsino> listarAtivas() {
        return repository.findByAtivoTrue().stream().map(mapper::toDomain).toList();
    }

    @Override
    public boolean existePorCodigo(final String codigo) {
        return repository.existsByCodigo(codigo);
    }

    @Override
    public boolean existePorCnpj(final String cnpj) {
        return repository.existsByCnpj(cnpj);
    }

    @Override
    public boolean existePorCnpjExcetoCodigo(final String cnpj, final String codigo) {
        return repository.existsByCnpjAndCodigoNot(cnpj, codigo);
    }
}
