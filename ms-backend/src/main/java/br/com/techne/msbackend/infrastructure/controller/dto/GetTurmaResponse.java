package br.com.techne.msbackend.infrastructure.controller.dto;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class GetTurmaResponse {

    private String codigo;
    private String codigoCurso;
    private String nome;
    private Integer anoLetivo;
    private Integer semestre;
    private String turno;
    private Integer vagas;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dataInicio;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dataFim;

    private Boolean ativo;

    public GetTurmaResponse() {}

    public GetTurmaResponse(
            final String codigo,
            final String codigoCurso,
            final String nome,
            final Integer anoLetivo,
            final Integer semestre,
            final String turno,
            final Integer vagas,
            final LocalDate dataInicio,
            final LocalDate dataFim,
            final Boolean ativo) {
        this.codigo = codigo;
        this.codigoCurso = codigoCurso;
        this.nome = nome;
        this.anoLetivo = anoLetivo;
        this.semestre = semestre;
        this.turno = turno;
        this.vagas = vagas;
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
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

    public Integer getAnoLetivo() {
        return anoLetivo;
    }

    public void setAnoLetivo(final Integer anoLetivo) {
        this.anoLetivo = anoLetivo;
    }

    public Integer getSemestre() {
        return semestre;
    }

    public void setSemestre(final Integer semestre) {
        this.semestre = semestre;
    }

    public String getTurno() {
        return turno;
    }

    public void setTurno(final String turno) {
        this.turno = turno;
    }

    public Integer getVagas() {
        return vagas;
    }

    public void setVagas(final Integer vagas) {
        this.vagas = vagas;
    }

    public LocalDate getDataInicio() {
        return dataInicio;
    }

    public void setDataInicio(final LocalDate dataInicio) {
        this.dataInicio = dataInicio;
    }

    public LocalDate getDataFim() {
        return dataFim;
    }

    public void setDataFim(final LocalDate dataFim) {
        this.dataFim = dataFim;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(final Boolean ativo) {
        this.ativo = ativo;
    }
}
