package br.com.techne.msbackend.infrastructure.persistence.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import br.com.techne.msbackend.infrastructure.persistence.entity.CursoEntity;

@Repository
public interface CursoJpaRepository extends JpaRepository<CursoEntity, Long> {

    Optional<CursoEntity> findByCodigo(String codigo);

    Page<CursoEntity> findByAtivoTrue(Pageable pageable);

    boolean existsByCodigo(String codigo);
}
