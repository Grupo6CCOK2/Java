package com.school.sptech.HaxaBack.dto;

import java.time.LocalDate;

public class DependenteResponseDto {

    private Integer idDependentes;
    private String nome;
    private String parentesco;
    private Integer fkUsuario;

    private LocalDate dataNascimento;
    public LocalDate getDataNascimento() { return dataNascimento; }
    public void setDataNascimento(LocalDate dataNascimento) { this.dataNascimento = dataNascimento; }

    public DependenteResponseDto() {
    }

    public DependenteResponseDto(Integer idDependentes, String nome, String parentesco, Integer fkUsuario) {
        this.idDependentes = idDependentes;
        this.nome = nome;
        this.parentesco = parentesco;
        this.fkUsuario = fkUsuario;
    }

    public Integer getIdDependentes() {
        return idDependentes;
    }

    public void setIdDependentes(Integer idDependentes) {
        this.idDependentes = idDependentes;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getParentesco() {
        return parentesco;
    }

    public void setParentesco(String parentesco) {
        this.parentesco = parentesco;
    }

    public Integer getFkUsuario() {
        return fkUsuario;
    }

    public void setFkUsuario(Integer fkUsuario) {
        this.fkUsuario = fkUsuario;
    }
}
