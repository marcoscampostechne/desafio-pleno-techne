package br.com.techne.msbackend.infrastructure.persistence.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import br.com.techne.msbackend.infrastructure.persistence.entity.DisciplinaEntity;

@Repository
public interface DisciplinaJpaRepository extends JpaRepository<DisciplinaEntity, Long> {

    Optional<DisciplinaEntity> findByIdCursoAndCodigo(Long idCurso, String codigo);

    Page<DisciplinaEntity> findByAtivoTrue(Pageable pageable);

    Page<DisciplinaEntity> findByIdCursoAndAtivoTrue(Long idCurso, Pageable pageable);

    boolean existsByIdCursoAndCodigo(Long idCurso, String codigo);
}
