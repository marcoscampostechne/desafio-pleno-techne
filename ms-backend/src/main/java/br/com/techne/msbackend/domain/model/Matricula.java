package br.com.techne.msbackend.domain.model;

import java.time.LocalDateTime;

public class Matricula {

    private Long id;
    private Long idAluno;
    private String registroAcademico;
    private Long idUnidadeEnsino;
    private String codigoUnidade;
    private Long idCurso;
    private String codigoCurso;
    private Long idTurma;
    private String codigoTurma;
    private String status;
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

    public String getRegistroAcademico() {
        return registroAcademico;
    }

    public void setRegistroAcademico(final String registroAcademico) {
        this.registroAcademico = registroAcademico;
    }

    public Long getIdUnidadeEnsino() {
        return idUnidadeEnsino;
    }

    public void setIdUnidadeEnsino(final Long idUnidadeEnsino) {
        this.idUnidadeEnsino = idUnidadeEnsino;
    }

    public String getCodigoUnidade() {
        return codigoUnidade;
    }

    public void setCodigoUnidade(final String codigoUnidade) {
        this.codigoUnidade = codigoUnidade;
    }

    public Long getIdCurso() {
        return idCurso;
    }

    public void setIdCurso(final Long idCurso) {
        this.idCurso = idCurso;
    }

    public String getCodigoCurso() {
        return codigoCurso;
    }

    public void setCodigoCurso(final String codigoCurso) {
        this.codigoCurso = codigoCurso;
    }

    public Long getIdTurma() {
        return idTurma;
    }

    public void setIdTurma(final Long idTurma) {
        this.idTurma = idTurma;
    }

    public String getCodigoTurma() {
        return codigoTurma;
    }

    public void setCodigoTurma(final String codigoTurma) {
        this.codigoTurma = codigoTurma;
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
