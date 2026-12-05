package com.school.sptech.HaxaBack.service;

import java.time.LocalTime;

/** Define como dois intervalos de atendimento são comparados. */
public interface EstrategiaConflitoAgenda {
    boolean conflita(LocalTime inicioNovo, LocalTime fimNovo,
                     LocalTime inicioExistente, LocalTime fimExistente);
}
