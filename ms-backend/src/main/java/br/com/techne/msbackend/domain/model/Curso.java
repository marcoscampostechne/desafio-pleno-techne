package br.com.techne.msbackend.domain.model;

public class Curso {

    private Long id;
    private Long idUnidadeEnsino;
    private String codigoUnidade;
    private String codigo;
    private String nome;
    private String descricao;
    private Integer cargaHoraria;
    private String modalidade;
    private Boolean ativo;

    public Long getId() {
        return id;
    }

    public void setId(final Long id) {
        this.id = id;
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
