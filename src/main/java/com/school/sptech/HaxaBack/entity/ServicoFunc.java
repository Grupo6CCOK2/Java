package com.school.sptech.HaxaBack.entity;

import jakarta.persistence.*;

@Entity
public class ServicoFunc {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "fk_funcionario")
    private Funcionario funcionario;

    @ManyToOne
    @JoinColumn(name = "fk_servico")
    private Servico servico;

    private Integer tempoDuracao;

    public ServicoFunc() {
    }

    public ServicoFunc(Long id, Funcionario funcionario, Servico servico, Integer tempoDuracao) {
        this.id = id;
        this.funcionario = funcionario;
        this.servico = servico;
        this.tempoDuracao = tempoDuracao;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Funcionario getFuncionario() {
        return funcionario;
    }

    public void setFuncionario(Funcionario funcionario) {
        this.funcionario = funcionario;
    }

    public Servico getServico() {
        return servico;
    }

    public void setServico(Servico servico) {
        this.servico = servico;
    }

    public Integer getTempoDuracao() {
        return tempoDuracao;
    }

    public void setTempoDuracao(Integer tempoDuracao) {
        this.tempoDuracao = tempoDuracao;
    }
}
