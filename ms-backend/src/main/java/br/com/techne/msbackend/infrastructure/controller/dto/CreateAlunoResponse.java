package br.com.techne.msbackend.infrastructure.controller.dto;

public class CreateAlunoResponse {

    private String nome;
    private String registroAcademico;

    public CreateAlunoResponse() {}

    public CreateAlunoResponse(final String nome, final String registroAcademico) {
        this.nome = nome;
        this.registroAcademico = registroAcademico;
    }

    public String getNome() {
        return nome;
    }

    public String getRegistroAcademico() {
        return registroAcademico;
    }

    public void setNome(final String nome) {
        this.nome = nome;
    }

    public void setRegistroAcademico(final String registroAcademico) {
        this.registroAcademico = registroAcademico;
    }
}
