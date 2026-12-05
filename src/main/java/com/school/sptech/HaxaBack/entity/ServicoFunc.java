package com.school.sptech.HaxaBack.entity;

import jakarta.persistence.*;

import java.io.Serializable;
import java.time.LocalTime;
import java.util.Objects;

@Entity
@Table(name = "Servico_func")
@IdClass(ServicoFunc.ServicoFuncId.class)
public class ServicoFunc {

    @Id
    @Column(name = "Funcionario_idFuncionario", nullable = false)
    private Integer funcionarioId;

    @Id
    @Column(name = "Servico_idServico", nullable = false)
    private Integer servicoId;

    @ManyToOne
    @JoinColumn(name = "Funcionario_idFuncionario", insertable = false, updatable = false, nullable = false)
    private Funcionario funcionario;

    @ManyToOne
    @JoinColumn(name = "Servico_idServico", insertable = false, updatable = false, nullable = false)
    private Servico servico;

    @Column(name = "tempo_duracao")
    private LocalTime tempoDuracao;

    public ServicoFunc() {
    }

    public ServicoFunc(Funcionario funcionario, Servico servico, LocalTime tempoDuracao) {
        setFuncionario(funcionario);
        setServico(servico);
        this.tempoDuracao = tempoDuracao;
    }

    public Integer getFuncionarioId() {
        return funcionarioId;
    }

    public void setFuncionarioId(Integer funcionarioId) {
        this.funcionarioId = funcionarioId;
    }

    public Integer getServicoId() {
        return servicoId;
    }

    public void setServicoId(Integer servicoId) {
        this.servicoId = servicoId;
    }

    public Funcionario getFuncionario() {
        return funcionario;
    }

    public void setFuncionario(Funcionario funcionario) {
        this.funcionario = funcionario;
        this.funcionarioId = funcionario != null ? funcionario.getId() : null;
    }

    public Servico getServico() {
        return servico;
    }

    public void setServico(Servico servico) {
        this.servico = servico;
        this.servicoId = servico != null ? servico.getIdServico() : null;
    }

    public LocalTime getTempoDuracao() {
        return tempoDuracao;
    }

    public void setTempoDuracao(LocalTime tempoDuracao) {
        this.tempoDuracao = tempoDuracao;
    }

    public static class ServicoFuncId implements Serializable {

        private Integer funcionarioId;
        private Integer servicoId;

        public ServicoFuncId() {
        }

        public ServicoFuncId(Integer funcionarioId, Integer servicoId) {
            this.funcionarioId = funcionarioId;
            this.servicoId = servicoId;
        }

        public Integer getFuncionarioId() {
            return funcionarioId;
        }

        public void setFuncionarioId(Integer funcionarioId) {
            this.funcionarioId = funcionarioId;
        }

        public Integer getServicoId() {
            return servicoId;
        }

        public void setServicoId(Integer servicoId) {
            this.servicoId = servicoId;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            ServicoFuncId that = (ServicoFuncId) o;
            return Objects.equals(funcionarioId, that.funcionarioId)
                    && Objects.equals(servicoId, that.servicoId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(funcionarioId, servicoId);
        }
    }
}
