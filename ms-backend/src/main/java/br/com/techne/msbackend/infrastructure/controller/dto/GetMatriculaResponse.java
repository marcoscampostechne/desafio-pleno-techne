package br.com.techne.msbackend.infrastructure.controller.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class GetMatriculaResponse {

    private Long id;
    private String registroAcademico;
    private String codigoUnidade;
    private String codigoCurso;
    private String codigoTurma;
    private String status;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime dataMatricula;

    public GetMatriculaResponse() {}

    public GetMatriculaResponse(
            final Long id,
            final String registroAcademico,
            final String codigoUnidade,
            final String codigoCurso,
            final String codigoTurma,
            final String status,
            final LocalDateTime dataMatricula) {
        this.id = id;
        this.registroAcademico = registroAcademico;
        this.codigoUnidade = codigoUnidade;
        this.codigoCurso = codigoCurso;
        this.codigoTurma = codigoTurma;
        this.status = status;
        this.dataMatricula = dataMatricula;
    }

    public Long getId() {
        return id;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public String getRegistroAcademico() {
        return registroAcademico;
    }

    public void setRegistroAcademico(final String registroAcademico) {
        this.registroAcademico = registroAcademico;
    }

    public String getCodigoUnidade() {
        return codigoUnidade;
    }

    public void setCodigoUnidade(final String codigoUnidade) {
        this.codigoUnidade = codigoUnidade;
    }

    public String getCodigoCurso() {
        return codigoCurso;
    }

    public void setCodigoCurso(final String codigoCurso) {
        this.codigoCurso = codigoCurso;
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
