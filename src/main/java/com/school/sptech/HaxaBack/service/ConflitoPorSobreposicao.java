package com.school.sptech.HaxaBack.service;

import org.springframework.stereotype.Component;

import java.time.LocalTime;

@Component
public class ConflitoPorSobreposicao implements EstrategiaConflitoAgenda {
    @Override
    public boolean conflita(LocalTime inicioNovo, LocalTime fimNovo,
                            LocalTime inicioExistente, LocalTime fimExistente) {
        return inicioNovo.isBefore(fimExistente)
                && inicioExistente.isBefore(fimNovo);
    }
}
