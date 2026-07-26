package br.com.techne.msbackend.infrastructure.controller.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class GetCursoResponse {

    private String codigo;
    private String codigoUnidade;
    private String nome;
    private String descricao;
    private Integer cargaHoraria;
    private String modalidade;
    private Boolean ativo;

    public GetCursoResponse() {}

    public GetCursoResponse(
            final String codigo,
            final String codigoUnidade,
            final String nome,
            final String descricao,
            final Integer cargaHoraria,
            final String modalidade,
            final Boolean ativo) {
        this.codigo = codigo;
        this.codigoUnidade = codigoUnidade;
        this.nome = nome;
        this.descricao = descricao;
        this.cargaHoraria = cargaHoraria;
        this.modalidade = modalidade;
        this.ativo = ativo;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(final String codigo) {
        this.codigo = codigo;
    }

    public String getCodigoUnidade() {
        return codigoUnidade;
    }

    public void setCodigoUnidade(final String codigoUnidade) {
        this.codigoUnidade = codigoUnidade;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(final String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(final String descricao) {
        this.descricao = descricao;
    }

    public Integer getCargaHoraria() {
        return cargaHoraria;
    }

    public void setCargaHoraria(final Integer cargaHoraria) {
        this.cargaHoraria = cargaHoraria;
    }

    public String getModalidade() {
        return modalidade;
    }

    public void setModalidade(final String modalidade) {
        this.modalidade = modalidade;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(final Boolean ativo) {
        this.ativo = ativo;
    }
}
