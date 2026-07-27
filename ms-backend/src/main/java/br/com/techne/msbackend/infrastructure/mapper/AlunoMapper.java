package br.com.techne.msbackend.infrastructure.mapper;

import org.springframework.stereotype.Component;

import br.com.techne.msbackend.domain.model.Aluno;
import br.com.techne.msbackend.infrastructure.controller.dto.CreateAlunoRequest;
import br.com.techne.msbackend.infrastructure.controller.dto.CreateAlunoResponse;
import br.com.techne.msbackend.infrastructure.controller.dto.GetAlunoResponse;
import br.com.techne.msbackend.infrastructure.controller.dto.UpdateAlunoRequest;
import br.com.techne.msbackend.infrastructure.persistence.entity.AlunoEntity;

@Component
public class AlunoMapper {

    public Aluno toDomain(final AlunoEntity alunoEntity) {
        final Aluno aluno = new Aluno();
        aluno.setId(alunoEntity.getId());
        aluno.setRegistroAcademico(alunoEntity.getRegistroAcademico());
        aluno.setNome(alunoEntity.getNome());
        aluno.setEmail(alunoEntity.getEmail());
        aluno.setCpf(alunoEntity.getCpf());
        aluno.setDataNascimento(alunoEntity.getDataNascimento());
        aluno.setTelefone(alunoEntity.getTelefone());
        aluno.setAtivo(alunoEntity.getAtivo());
        return aluno;
    }

    public Aluno toDomain(final CreateAlunoRequest request) {
        final Aluno aluno = new Aluno();
        aluno.setNome(request.getNome());
        aluno.setEmail(request.getEmail());
        aluno.setCpf(request.getCpf());
        aluno.setDataNascimento(request.getDataNascimento());
        aluno.setTelefone(request.getTelefone());
        return aluno;
    }

    public Aluno toDomain(final UpdateAlunoRequest request) {
        final Aluno aluno = new Aluno();
        aluno.setNome(request.getNome());
        aluno.setEmail(request.getEmail());
        aluno.setCpf(request.getCpf());
        aluno.setDataNascimento(request.getDataNascimento());
        aluno.setTelefone(request.getTelefone());
        aluno.setAtivo(request.getAtivo());
        return aluno;
    }

    public AlunoEntity toEntity(final Aluno aluno) {
        final AlunoEntity alunoEntity = new AlunoEntity();
        alunoEntity.setId(aluno.getId());
        alunoEntity.setRegistroAcademico(
                aluno.getRegistroAcademico() != null ? aluno.getRegistroAcademico() : "");
        alunoEntity.setNome(aluno.getNome());
        alunoEntity.setEmail(aluno.getEmail());
        alunoEntity.setCpf(aluno.getCpf());
        alunoEntity.setDataNascimento(aluno.getDataNascimento());
        alunoEntity.setTelefone(aluno.getTelefone());
        alunoEntity.setAtivo(aluno.getAtivo() != null ? aluno.getAtivo() : Boolean.TRUE);
        return alunoEntity;
    }

    public void updateEntity(final AlunoEntity entity, final Aluno domain) {
        entity.setNome(domain.getNome());
        entity.setEmail(domain.getEmail());
        entity.setCpf(domain.getCpf());
        entity.setDataNascimento(domain.getDataNascimento());
        entity.setTelefone(domain.getTelefone());
        if (domain.getAtivo() != null) {
            entity.setAtivo(domain.getAtivo());
        }
    }

    public GetAlunoResponse toResponse(final Aluno aluno) {
        return new GetAlunoResponse(
                aluno.getRegistroAcademico(),
                aluno.getNome(),
                aluno.getEmail(),
                aluno.getCpf(),
                aluno.getDataNascimento(),
                aluno.getTelefone(),
                aluno.getAtivo());
    }

    public CreateAlunoResponse toCreateResponse(final Aluno aluno) {
        return new CreateAlunoResponse(aluno.getNome(), aluno.getRegistroAcademico());
    }
}
