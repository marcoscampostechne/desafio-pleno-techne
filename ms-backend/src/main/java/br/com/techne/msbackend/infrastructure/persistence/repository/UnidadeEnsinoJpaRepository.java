package br.com.techne.msbackend.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import br.com.techne.msbackend.infrastructure.persistence.entity.UnidadeEnsinoEntity;

@Repository
public interface UnidadeEnsinoJpaRepository extends JpaRepository<UnidadeEnsinoEntity, Long> {

    Optional<UnidadeEnsinoEntity> findByCodigo(String codigo);

    List<UnidadeEnsinoEntity> findByAtivoTrue();

    boolean existsByCodigo(String codigo);

    boolean existsByCnpj(String cnpj);

    boolean existsByCnpjAndCodigoNot(String cnpj, String codigo);
}
