package br.com.techne.msbackend.infrastructure.mapper;

import org.springframework.stereotype.Component;

import br.com.techne.msbackend.domain.model.Aluno;
import br.com.techne.msbackend.infrastructure.controller.dto.GetAlunoResponse;
import br.com.techne.msbackend.infrastructure.persistence.entity.AlunoEntity;

@Component
public class AlunoMapper {

    public Aluno toDomain(final AlunoEntity alunoEntity) {
        final Aluno aluno = new Aluno();
        aluno.setRegistroAcademico(alunoEntity.getRegistroAcademico());
        aluno.setNome(alunoEntity.getNome());
        aluno.setEmail(alunoEntity.getEmail());
        aluno.setCpf(alunoEntity.getCpf());
        aluno.setDataNascimento(alunoEntity.getDataNascimento());
        aluno.setTelefone(alunoEntity.getTelefone());
        aluno.setMatricula(alunoEntity.getMatricula());
        aluno.setAtivo(alunoEntity.getAtivo());
        return aluno;
    }

    public AlunoEntity toEntity(final Aluno aluno) {
        final AlunoEntity alunoEntity = new AlunoEntity();
        alunoEntity.setNome(aluno.getNome());
        alunoEntity.setEmail(aluno.getEmail());
        alunoEntity.setCpf(aluno.getCpf());
        alunoEntity.setDataNascimento(aluno.getDataNascimento());
        alunoEntity.setTelefone(aluno.getTelefone());
        alunoEntity.setMatricula(aluno.getMatricula());
        alunoEntity.setAtivo(aluno.getAtivo());
        return alunoEntity;
    }

    public GetAlunoResponse toResponse(final Aluno aluno) {
        return new GetAlunoResponse(
                aluno.getRegistroAcademico(),
                aluno.getNome(),
                aluno.getEmail(),
                aluno.getCpf(),
                aluno.getDataNascimento(),
                aluno.getTelefone(),
                aluno.getMatricula(),
                aluno.getAtivo());
    }
}
