package br.com.techne.msbackend.infrastructure.controller.dto;

public class CreateMatriculaResponse {

    private Long id;
    private String registroAcademico;
    private String codigoTurma;
    private String status;

    public CreateMatriculaResponse() {}

    public CreateMatriculaResponse(
            final Long id,
            final String registroAcademico,
            final String codigoTurma,
            final String status) {
        this.id = id;
        this.registroAcademico = registroAcademico;
        this.codigoTurma = codigoTurma;
        this.status = status;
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
}
