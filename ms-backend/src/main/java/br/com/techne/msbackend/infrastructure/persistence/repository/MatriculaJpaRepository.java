package br.com.techne.msbackend.infrastructure.persistence.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import br.com.techne.msbackend.infrastructure.persistence.entity.MatriculaEntity;

@Repository
public interface MatriculaJpaRepository extends JpaRepository<MatriculaEntity, Long> {

    boolean existsByIdAlunoAndIdTurma(Long idAluno, Long idTurma);

    List<MatriculaEntity> findByIdAluno(Long idAluno);

    List<MatriculaEntity> findByIdTurma(Long idTurma);

    List<MatriculaEntity> findAllByOrderByDataMatriculaDesc();
}
