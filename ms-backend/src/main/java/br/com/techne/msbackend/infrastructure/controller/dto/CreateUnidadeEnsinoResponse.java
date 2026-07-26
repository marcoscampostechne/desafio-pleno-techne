package br.com.techne.msbackend.infrastructure.controller.dto;

public class CreateUnidadeEnsinoResponse {

    private String codigo;
    private String nome;

    public CreateUnidadeEnsinoResponse() {}

    public CreateUnidadeEnsinoResponse(final String codigo, final String nome) {
        this.codigo = codigo;
        this.nome = nome;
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
}
