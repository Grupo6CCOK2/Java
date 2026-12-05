package com.school.sptech.HaxaBack.dto;

import com.school.sptech.HaxaBack.entity.StatusAgendamento;
import jakarta.validation.constraints.NotNull;

public class AgendamentoStatusRequestDto {

    @NotNull
    private StatusAgendamento status;

    public StatusAgendamento getStatus() {
        return status;
    }

    public void setStatus(StatusAgendamento status) {
        this.status = status;
    }
}
