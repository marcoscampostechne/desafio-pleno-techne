package br.com.techne.msbackend.infrastructure.adapters;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import br.com.techne.msbackend.application.model.PageResult;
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
    public PageResult<UnidadeEnsino> listarAtivas(final int page, final int size) {
        final Page<UnidadeEnsinoEntity> result = repository.findByAtivoTrue(PageRequest.of(page, size));
        return new PageResult<>(
                result.getContent().stream().map(mapper::toDomain).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements());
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
