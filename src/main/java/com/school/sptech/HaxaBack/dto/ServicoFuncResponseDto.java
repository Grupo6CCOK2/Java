package com.school.sptech.HaxaBack.dto;

import java.time.LocalTime;

public class ServicoFuncResponseDto {

    private LocalTime tempoDuracao;
    private FuncionarioResponseResumidoDto funcionario;
    private ServicoResponseResumidoDto servico;

    public static class FuncionarioResponseResumidoDto {
        private String nome;
        private String sobrenome;

        public String getNome() {
            return nome;
        }

        public void setNome(String nome) {
            this.nome = nome;
        }

        public String getSobrenome() {
            return sobrenome;
        }

        public void setSobrenome(String sobrenome) {
            this.sobrenome = sobrenome;
        }
    }

    public static class ServicoResponseResumidoDto {
        private String tipoServico;

        public String getTipoServico() {
            return tipoServico;
        }

        public void setTipoServico(String tipoServico) {
            this.tipoServico = tipoServico;
        }
    }

    public ServicoFuncResponseDto() {
    }

    public ServicoFuncResponseDto(LocalTime tempoDuracao, FuncionarioResponseResumidoDto funcionario, ServicoResponseResumidoDto servico) {
        this.tempoDuracao = tempoDuracao;
        this.funcionario = funcionario;
        this.servico = servico;
    }

    public LocalTime getTempoDuracao() {
        return tempoDuracao;
    }

    public void setTempoDuracao(LocalTime tempoDuracao) {
        this.tempoDuracao = tempoDuracao;
    }

    public FuncionarioResponseResumidoDto getFuncionario() {
        return funcionario;
    }

    public void setFuncionario(FuncionarioResponseResumidoDto funcionario) {
        this.funcionario = funcionario;
    }

    public ServicoResponseResumidoDto getServico() {
        return servico;
    }

    public void setServico(ServicoResponseResumidoDto servico) {
        this.servico = servico;
    }
}
