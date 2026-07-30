package br.com.techne.msbackend.infrastructure.persistence.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import br.com.techne.msbackend.infrastructure.persistence.entity.AlunoEntity;

@Repository
public interface AlunoJpaRepository extends JpaRepository<AlunoEntity, Long> {

    Optional<AlunoEntity> findByRegistroAcademico(String registroAcademico);

    Page<AlunoEntity> findByAtivoTrue(Pageable pageable);

    boolean existsByEmail(String email);

    boolean existsByCpf(String cpf);

    boolean existsByEmailAndRegistroAcademicoNot(String email, String registroAcademico);

    boolean existsByCpfAndRegistroAcademicoNot(String cpf, String registroAcademico);
}
