package br.com.techne.msbackend.infrastructure.controller.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CreateMatriculaRequest {

    @NotBlank
    @Size(max = 30)
    private String registroAcademico;

    @NotBlank
    @Size(max = 20)
    private String codigoUnidade;

    @NotBlank
    @Size(max = 20)
    private String codigoCurso;

    @NotBlank
    @Size(max = 20)
    private String codigoTurma;

    public CreateMatriculaRequest() {}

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
}
