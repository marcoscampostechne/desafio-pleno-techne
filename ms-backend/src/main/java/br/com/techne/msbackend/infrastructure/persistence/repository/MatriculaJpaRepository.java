package br.com.techne.msbackend.infrastructure.persistence.repository;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import br.com.techne.msbackend.infrastructure.persistence.entity.MatriculaEntity;

@Repository
public interface MatriculaJpaRepository extends JpaRepository<MatriculaEntity, Long> {

    boolean existsByIdAlunoAndIdTurma(Long idAluno, Long idTurma);

    Page<MatriculaEntity> findByIdAluno(Long idAluno, Pageable pageable);

    Page<MatriculaEntity> findByIdTurma(Long idTurma, Pageable pageable);

    Page<MatriculaEntity> findAllByOrderByDataMatriculaDesc(Pageable pageable);
}
