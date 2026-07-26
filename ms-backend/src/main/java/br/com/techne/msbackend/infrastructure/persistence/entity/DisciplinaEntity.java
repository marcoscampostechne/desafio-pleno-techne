package br.com.techne.msbackend.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "T_DISCIPLINA")
public class DisciplinaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_DISCIPLINA")
    private Long id;

    @Column(name = "ID_CURSO", nullable = false)
    private Long idCurso;

    @Column(name = "COD_DISCIPLINA", nullable = false, length = 20)
    private String codigo;

    @Column(name = "NOME_DISCIPLINA", nullable = false, length = 150)
    private String nome;

    @Column(name = "CARGA_HORARIA", nullable = false)
    private Integer cargaHoraria;

    @Column(name = "NUM_PERIODO")
    private Integer periodo;

    @Column(name = "ATIVO", nullable = false)
    private Boolean ativo = true;

    public Long getId() {
        return id;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public Long getIdCurso() {
        return idCurso;
    }

    public void setIdCurso(final Long idCurso) {
        this.idCurso = idCurso;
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
