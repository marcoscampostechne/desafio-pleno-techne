package br.com.techne.msbackend.infrastructure.adapters;

import java.util.Optional;

import org.springframework.stereotype.Component;

import br.com.techne.msbackend.application.ports.AlunoPort;
import br.com.techne.msbackend.domain.model.Aluno;
import br.com.techne.msbackend.infrastructure.mapper.AlunoMapper;
import br.com.techne.msbackend.infrastructure.persistence.entity.AlunoEntity;
import br.com.techne.msbackend.infrastructure.persistence.repository.AlunoJpaRepository;

@Component
public class AlunoJpaAdapter implements AlunoPort {

    private final AlunoJpaRepository alunoJpaRepository;
    private final AlunoMapper alunoMapper;

    public AlunoJpaAdapter(final AlunoJpaRepository alunoJpaRepository, final AlunoMapper alunoMapper) {
        this.alunoJpaRepository = alunoJpaRepository;
        this.alunoMapper = alunoMapper;
    }

    @Override
    public Aluno salvar(final Aluno aluno) {
        final AlunoEntity alunoEntity = alunoMapper.toEntity(aluno);
        return alunoMapper.toDomain(alunoJpaRepository.save(alunoEntity));
    }

    @Override
    public Optional<Aluno> buscarPorRegistroAcademico(final String registroAcademico) {
        return alunoJpaRepository.findByRegistroAcademico(registroAcademico)
                .map(alunoMapper::toDomain);
    }
}
