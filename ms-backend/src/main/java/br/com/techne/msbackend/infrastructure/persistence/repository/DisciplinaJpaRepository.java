package br.com.techne.msbackend.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import br.com.techne.msbackend.infrastructure.persistence.entity.DisciplinaEntity;

@Repository
public interface DisciplinaJpaRepository extends JpaRepository<DisciplinaEntity, Long> {

    Optional<DisciplinaEntity> findByIdCursoAndCodigo(Long idCurso, String codigo);

    List<DisciplinaEntity> findByAtivoTrue();

    List<DisciplinaEntity> findByIdCursoAndAtivoTrue(Long idCurso);

    boolean existsByIdCursoAndCodigo(Long idCurso, String codigo);
}
