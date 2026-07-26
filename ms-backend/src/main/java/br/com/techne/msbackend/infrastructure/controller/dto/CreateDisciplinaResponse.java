package br.com.techne.msbackend.infrastructure.controller.dto;

public class CreateDisciplinaResponse {

    private String codigo;
    private String nome;
    private String codigoCurso;

    public CreateDisciplinaResponse() {}

    public CreateDisciplinaResponse(final String codigo, final String nome, final String codigoCurso) {
        this.codigo = codigo;
        this.nome = nome;
        this.codigoCurso = codigoCurso;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(final String codigo) {
        this.codigo = codigo;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(final String nome) {
        this.nome = nome;
    }

    public String getCodigoCurso() {
        return codigoCurso;
    }

    public void setCodigoCurso(final String codigoCurso) {
        this.codigoCurso = codigoCurso;
    }
}
