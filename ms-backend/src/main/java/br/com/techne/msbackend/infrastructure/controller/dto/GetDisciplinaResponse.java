package br.com.techne.msbackend.infrastructure.controller.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class GetDisciplinaResponse {

    private String codigo;
    private String codigoCurso;
    private String nome;
    private Integer cargaHoraria;
    private Integer periodo;
    private Boolean ativo;

    public GetDisciplinaResponse() {}

    public GetDisciplinaResponse(
            final String codigo,
            final String codigoCurso,
            final String nome,
            final Integer cargaHoraria,
            final Integer periodo,
            final Boolean ativo) {
        this.codigo = codigo;
        this.codigoCurso = codigoCurso;
        this.nome = nome;
        this.cargaHoraria = cargaHoraria;
        this.periodo = periodo;
        this.ativo = ativo;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(final String codigo) {
        this.codigo = codigo;
    }

    public String getCodigoCurso() {
        return codigoCurso;
    }

    public void setCodigoCurso(final String codigoCurso) {
        this.codigoCurso = codigoCurso;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(final String nome) {
        this.nome = nome;
    }

    public Integer getCargaHoraria() {
        return cargaHoraria;
    }

    public void setCargaHoraria(final Integer cargaHoraria) {
        this.cargaHoraria = cargaHoraria;
    }

    public Integer getPeriodo() {
        return periodo;
    }

    public void setPeriodo(final Integer periodo) {
        this.periodo = periodo;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(final Boolean ativo) {
        this.ativo = ativo;
    }
}
