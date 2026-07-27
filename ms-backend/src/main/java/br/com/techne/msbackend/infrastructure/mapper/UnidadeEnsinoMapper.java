package br.com.techne.msbackend.infrastructure.mapper;

import org.springframework.stereotype.Component;

import br.com.techne.msbackend.domain.model.UnidadeEnsino;
import br.com.techne.msbackend.infrastructure.controller.dto.CreateUnidadeEnsinoRequest;
import br.com.techne.msbackend.infrastructure.controller.dto.CreateUnidadeEnsinoResponse;
import br.com.techne.msbackend.infrastructure.controller.dto.GetUnidadeEnsinoResponse;
import br.com.techne.msbackend.infrastructure.controller.dto.UpdateUnidadeEnsinoRequest;
import br.com.techne.msbackend.infrastructure.persistence.entity.UnidadeEnsinoEntity;

@Component
public class UnidadeEnsinoMapper {

    public UnidadeEnsino toDomain(final UnidadeEnsinoEntity entity) {
        final UnidadeEnsino domain = new UnidadeEnsino();
        domain.setId(entity.getId());
        domain.setCodigo(entity.getCodigo());
        domain.setNome(entity.getNome());
        domain.setCnpj(entity.getCnpj());
        domain.setEmail(entity.getEmail());
        domain.setTelefone(entity.getTelefone());
        domain.setEndereco(entity.getEndereco());
        domain.setCidade(entity.getCidade());
        domain.setUf(entity.getUf());
        domain.setCep(entity.getCep());
        domain.setAtivo(entity.getAtivo());
        return domain;
    }

    public UnidadeEnsino toDomain(final CreateUnidadeEnsinoRequest request) {
        final UnidadeEnsino domain = new UnidadeEnsino();
        domain.setCodigo(request.getCodigo());
        domain.setNome(request.getNome());
        domain.setCnpj(request.getCnpj());
        domain.setEmail(request.getEmail());
        domain.setTelefone(request.getTelefone());
        domain.setEndereco(request.getEndereco());
        domain.setCidade(request.getCidade());
        domain.setUf(request.getUf());
        domain.setCep(request.getCep());
        return domain;
    }

    public UnidadeEnsino toDomain(final UpdateUnidadeEnsinoRequest request) {
        final UnidadeEnsino domain = new UnidadeEnsino();
        domain.setNome(request.getNome());
        domain.setCnpj(request.getCnpj());
        domain.setEmail(request.getEmail());
        domain.setTelefone(request.getTelefone());
        domain.setEndereco(request.getEndereco());
        domain.setCidade(request.getCidade());
        domain.setUf(request.getUf());
        domain.setCep(request.getCep());
        domain.setAtivo(request.getAtivo());
        return domain;
    }

    public UnidadeEnsinoEntity toEntity(final UnidadeEnsino domain) {
        final UnidadeEnsinoEntity entity = new UnidadeEnsinoEntity();
        entity.setId(domain.getId());
        entity.setCodigo(domain.getCodigo());
        entity.setNome(domain.getNome());
        entity.setCnpj(domain.getCnpj());
        entity.setEmail(domain.getEmail());
        entity.setTelefone(domain.getTelefone());
        entity.setEndereco(domain.getEndereco());
        entity.setCidade(domain.getCidade());
        entity.setUf(domain.getUf());
        entity.setCep(domain.getCep());
        entity.setAtivo(domain.getAtivo() != null ? domain.getAtivo() : Boolean.TRUE);
        return entity;
    }

    public void updateEntity(final UnidadeEnsinoEntity entity, final UnidadeEnsino domain) {
        entity.setNome(domain.getNome());
        entity.setCnpj(domain.getCnpj());
        entity.setEmail(domain.getEmail());
        entity.setTelefone(domain.getTelefone());
        entity.setEndereco(domain.getEndereco());
        entity.setCidade(domain.getCidade());
        entity.setUf(domain.getUf());
        entity.setCep(domain.getCep());
        if (domain.getAtivo() != null) {
            entity.setAtivo(domain.getAtivo());
        }
    }

    public GetUnidadeEnsinoResponse toResponse(final UnidadeEnsino domain) {
        return new GetUnidadeEnsinoResponse(
                domain.getCodigo(),
                domain.getNome(),
                domain.getCnpj(),
                domain.getEmail(),
                domain.getTelefone(),
                domain.getEndereco(),
                domain.getCidade(),
                domain.getUf(),
                domain.getCep(),
                domain.getAtivo());
    }

    public CreateUnidadeEnsinoResponse toCreateResponse(final UnidadeEnsino domain) {
        return new CreateUnidadeEnsinoResponse(domain.getCodigo(), domain.getNome());
    }
}
