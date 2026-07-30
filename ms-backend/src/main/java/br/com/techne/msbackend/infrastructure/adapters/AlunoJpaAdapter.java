package br.com.techne.msbackend.infrastructure.adapters;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import br.com.techne.msbackend.application.model.PageResult;
import br.com.techne.msbackend.application.ports.AlunoPort;
import br.com.techne.msbackend.domain.model.Aluno;
import br.com.techne.msbackend.infrastructure.mapper.AlunoMapper;
import br.com.techne.msbackend.infrastructure.persistence.entity.AlunoEntity;
import br.com.techne.msbackend.infrastructure.persistence.repository.AlunoJpaRepository;

import jakarta.persistence.EntityManager;

@Component
public class AlunoJpaAdapter implements AlunoPort {

    private final AlunoJpaRepository alunoJpaRepository;
    private final AlunoMapper alunoMapper;
    private final EntityManager entityManager;

    public AlunoJpaAdapter(
            final AlunoJpaRepository alunoJpaRepository,
            final AlunoMapper alunoMapper,
            final EntityManager entityManager) {
        this.alunoJpaRepository = alunoJpaRepository;
        this.alunoMapper = alunoMapper;
        this.entityManager = entityManager;
    }

    @Override
    @Transactional
    public Aluno salvar(final Aluno aluno) {
        if (aluno.getId() != null) {
            final AlunoEntity existing = alunoJpaRepository.findById(aluno.getId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Aluno não encontrado para o id: " + aluno.getId()));
            alunoMapper.updateEntity(existing, aluno);
            return alunoMapper.toDomain(alunoJpaRepository.save(existing));
        }

        final AlunoEntity entity = alunoMapper.toEntity(aluno);
        final AlunoEntity saved = alunoJpaRepository.saveAndFlush(entity);
        entityManager.refresh(saved);
        return alunoMapper.toDomain(saved);
    }

    @Override
    public Optional<Aluno> buscarPorId(final Long id) {
        return alunoJpaRepository.findById(id).map(alunoMapper::toDomain);
    }

    @Override
    public Optional<Aluno> buscarPorRegistroAcademico(final String registroAcademico) {
        return alunoJpaRepository.findByRegistroAcademico(registroAcademico)
                .map(alunoMapper::toDomain);
    }

    @Override
    public PageResult<Aluno> listarAtivos(final int page, final int size) {
        final Page<AlunoEntity> result = alunoJpaRepository.findByAtivoTrue(PageRequest.of(page, size));
        return new PageResult<>(
                result.getContent().stream().map(alunoMapper::toDomain).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements());
    }

    @Override
    public boolean existePorEmail(final String email) {
        return alunoJpaRepository.existsByEmail(email);
    }

    @Override
    public boolean existePorCpf(final String cpf) {
        return alunoJpaRepository.existsByCpf(cpf);
    }

    @Override
    public boolean existePorEmailDiferenteDoRegistro(final String email, final String registroAcademico) {
        return alunoJpaRepository.existsByEmailAndRegistroAcademicoNot(email, registroAcademico);
    }

    @Override
    public boolean existePorCpfDiferenteDoRegistro(final String cpf, final String registroAcademico) {
        return alunoJpaRepository.existsByCpfAndRegistroAcademicoNot(cpf, registroAcademico);
    }
}
