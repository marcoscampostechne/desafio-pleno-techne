package br.com.techne.msbackend.infrastructure.persistence.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "T_MATRICULA")
public class MatriculaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_MATRICULA")
    private Long id;

    @Column(name = "ID_ALUNO", nullable = false)
    private Long idAluno;

    @Column(name = "ID_UNIDADE_ENSINO", nullable = false)
    private Long idUnidadeEnsino;

    @Column(name = "ID_CURSO", nullable = false)
    private Long idCurso;

    @Column(name = "ID_TURMA", nullable = false)
    private Long idTurma;

    @Column(name = "STATUS", nullable = false, length = 20)
    private String status = "PENDENTE";

    @Column(name = "DATA_MATRICULA", nullable = false)
    private LocalDateTime dataMatricula;

    public Long getId() {
        return id;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public Long getIdAluno() {
        return idAluno;
    }

    public void setIdAluno(final Long idAluno) {
        this.idAluno = idAluno;
    }

    public Long getIdUnidadeEnsino() {
        return idUnidadeEnsino;
    }

    public void setIdUnidadeEnsino(final Long idUnidadeEnsino) {
        this.idUnidadeEnsino = idUnidadeEnsino;
    }

    public Long getIdCurso() {
        return idCurso;
    }

    public void setIdCurso(final Long idCurso) {
        this.idCurso = idCurso;
    }

    public Long getIdTurma() {
        return idTurma;
    }

    public void setIdTurma(final Long idTurma) {
        this.idTurma = idTurma;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(final String status) {
        this.status = status;
    }

    public LocalDateTime getDataMatricula() {
        return dataMatricula;
    }

    public void setDataMatricula(final LocalDateTime dataMatricula) {
        this.dataMatricula = dataMatricula;
    }
}
