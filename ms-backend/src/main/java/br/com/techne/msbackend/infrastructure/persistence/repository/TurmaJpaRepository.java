package br.com.techne.msbackend.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import br.com.techne.msbackend.infrastructure.persistence.entity.TurmaEntity;

@Repository
public interface TurmaJpaRepository extends JpaRepository<TurmaEntity, Long> {

    Optional<TurmaEntity> findByCodigo(String codigo);

    List<TurmaEntity> findByAtivoTrue();

    boolean existsByCodigo(String codigo);
}
