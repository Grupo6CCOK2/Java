package com.school.sptech.HaxaBack.service;

import org.junit.jupiter.api.Test;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

class ConflitoPorSobreposicaoTest {

    private final ConflitoPorSobreposicao estrategia = new ConflitoPorSobreposicao();

    @Test
    void deveDetectarSobreposicaoParcial() {
        assertTrue(estrategia.conflita(
                LocalTime.of(10, 15), LocalTime.of(11, 0),
                LocalTime.of(10, 45), LocalTime.of(11, 30)));
    }

    @Test
    void devePermitirAtendimentoQueComecaQuandoOutroTermina() {
        assertFalse(estrategia.conflita(
                LocalTime.of(11, 0), LocalTime.of(11, 30),
                LocalTime.of(10, 30), LocalTime.of(11, 0)));
    }
}
