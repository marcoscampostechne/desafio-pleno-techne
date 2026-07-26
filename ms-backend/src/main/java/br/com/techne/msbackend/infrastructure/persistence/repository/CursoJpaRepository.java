package br.com.techne.msbackend.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import br.com.techne.msbackend.infrastructure.persistence.entity.CursoEntity;

@Repository
public interface CursoJpaRepository extends JpaRepository<CursoEntity, Long> {

    Optional<CursoEntity> findByCodigo(String codigo);

    List<CursoEntity> findByAtivoTrue();

    boolean existsByCodigo(String codigo);
}
