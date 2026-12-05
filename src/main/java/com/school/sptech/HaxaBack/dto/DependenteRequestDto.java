package com.school.sptech.HaxaBack.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class DependenteRequestDto {

    @NotBlank
    @Size(max = 45)
    private String nome;

    @NotBlank
    @Size(max = 45)
    private String parentesco;

    @NotNull
    private Integer fkUsuario;

    public DependenteRequestDto() {
    }

    public DependenteRequestDto(String nome, String parentesco, Integer fkUsuario) {
        this.nome = nome;
        this.parentesco = parentesco;
        this.fkUsuario = fkUsuario;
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
