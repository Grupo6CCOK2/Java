package com.school.sptech.HaxaBack.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalTime;

public class ServicoFuncRequestDto {

    @NotNull
    private Integer funcionario;

    @NotNull
    private Integer servico;

    @NotNull
    private LocalTime tempoDuracao;

    public ServicoFuncRequestDto() {
    }

    public ServicoFuncRequestDto(Integer funcionario, Integer servico, LocalTime tempoDuracao) {
        this.funcionario = funcionario;
        this.servico = servico;
        this.tempoDuracao = tempoDuracao;
    }

    public Integer getFuncionario() {
        return funcionario;
    }

    public void setFuncionario(Integer funcionario) {
        this.funcionario = funcionario;
    }

    public Integer getServico() {
        return servico;
    }

    public void setServico(Integer servico) {
        this.servico = servico;
    }

    public LocalTime getTempoDuracao() {
        return tempoDuracao;
    }

    public void setTempoDuracao(LocalTime tempoDuracao) {
        this.tempoDuracao = tempoDuracao;
    }
}
