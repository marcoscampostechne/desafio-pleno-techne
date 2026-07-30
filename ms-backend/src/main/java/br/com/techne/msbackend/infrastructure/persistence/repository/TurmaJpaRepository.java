package br.com.techne.msbackend.infrastructure.persistence.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import br.com.techne.msbackend.infrastructure.persistence.entity.TurmaEntity;

@Repository
public interface TurmaJpaRepository extends JpaRepository<TurmaEntity, Long> {

    Optional<TurmaEntity> findByCodigo(String codigo);

    Page<TurmaEntity> findByAtivoTrue(Pageable pageable);

    boolean existsByCodigo(String codigo);
}
