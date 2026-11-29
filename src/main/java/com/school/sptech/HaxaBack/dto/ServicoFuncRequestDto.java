package com.school.sptech.HaxaBack.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class ServicoFuncRequestDto {

    // Tive que colocar Integer pq o Funcionario já está como Integer e preciso que sejam iguais pra utilizar o repository de funcionario na Service de ServicoFunc
    @NotNull
    private Integer funcionario;

    @NotNull
    private Integer servico;

    @NotNull
    @Positive
    private Integer tempoDuracao;

    public ServicoFuncRequestDto() {
    }

    public ServicoFuncRequestDto(Integer funcionario, Integer servico, Integer tempoDuracao) {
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

    public Integer getTempoDuracao() {
        return tempoDuracao;
    }

    public void setTempoDuracao(Integer tempoDuracao) {
        this.tempoDuracao = tempoDuracao;
    }
}
