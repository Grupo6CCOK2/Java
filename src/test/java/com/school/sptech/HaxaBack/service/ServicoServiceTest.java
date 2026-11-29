package com.school.sptech.HaxaBack.service;

import com.school.sptech.HaxaBack.entity.Servico;
import com.school.sptech.HaxaBack.exception.ObjetoDuplicadoException;
import com.school.sptech.HaxaBack.exception.ObjetoNaoEncontradoException;
import com.school.sptech.HaxaBack.repository.ServicoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServicoServiceTest {

    @Mock
    private ServicoRepository servicoRepository;

    @InjectMocks
    private ServicoService servicoService;

    @Test
    void deveBuscarTodosOsServicos() {
        List<Servico> servicos = new ArrayList<>();
        servicos.add(new Servico());
        servicos.add(new Servico());

        when(servicoRepository.findAll()).thenReturn(servicos);

        List<Servico> resultado = servicoService.buscarServicos();

        if (!resultado.isEmpty()) {
            assertEquals(2, resultado.size());
        } else {
            fail("Deveria retornar serviços");
        }

        verify(servicoRepository).findAll();
    }

    @Test
    void deveRetornarListaVaziaDeServicos() {
        when(servicoRepository.findAll()).thenReturn(new ArrayList<>());

        List<Servico> resultado = servicoService.buscarServicos();

        if (resultado.isEmpty()) {
            assertTrue(resultado.isEmpty());
        } else {
            fail("A lista deveria estar vazia");
        }

        verify(servicoRepository).findAll();
    }

    @Test
    void deveBuscarServicoPorId() {
        Servico servico = new Servico();

        when(servicoRepository.findById(1)).thenReturn(Optional.of(servico));

        Servico resultado = servicoService.buscarPorId(1);

        assertEquals(servico, resultado);
        verify(servicoRepository).findById(1);
    }

    @Test
    void deveLancarExcecaoQuandoServicoNaoForEncontrado() {
        when(servicoRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(
                ObjetoNaoEncontradoException.class,
                () -> servicoService.buscarPorId(1)
        );

        verify(servicoRepository).findById(1);
    }

    @Test
    void deveCadastrarServico() {
        Servico servico = new Servico();

        when(servicoRepository.existsByTipoServico(servico.getTipoServico()))
                .thenReturn(false);
        when(servicoRepository.save(servico)).thenReturn(servico);

        Servico resultado = servicoService.cadastrarServico(servico);

        assertNotNull(resultado);
        assertEquals(servico, resultado);

        verify(servicoRepository).existsByTipoServico(servico.getTipoServico());
        verify(servicoRepository).save(servico);
    }

    @Test
    void deveLancarExcecaoQuandoTipoServicoJaEstiverCadastrado() {
        Servico servico = new Servico();

        when(servicoRepository.existsByTipoServico(servico.getTipoServico()))
                .thenReturn(true);

        assertThrows(
                ObjetoDuplicadoException.class,
                () -> servicoService.cadastrarServico(servico)
        );

        verify(servicoRepository).existsByTipoServico(servico.getTipoServico());
        verify(servicoRepository, never()).save(any(Servico.class));
    }

    @Test
    void deveAtualizarServico() {
        Servico servico = new Servico();

        when(servicoRepository.existsById(1)).thenReturn(true);
        when(servicoRepository.existsByTipoServicoAndIdServicoNot(
                servico.getTipoServico(), 1
        )).thenReturn(false);
        when(servicoRepository.save(servico)).thenReturn(servico);

        Servico resultado = servicoService.atualizarServico(1, servico);

        assertNotNull(resultado);
        assertEquals(1, resultado.getIdServico());
        assertEquals(servico, resultado);

        verify(servicoRepository).existsById(1);
        verify(servicoRepository).existsByTipoServicoAndIdServicoNot(
                servico.getTipoServico(), 1
        );
        verify(servicoRepository).save(servico);
    }

    @Test
    void deveLancarExcecaoQuandoServicoNaoExistirNaAtualizacao() {
        Servico servico = new Servico();

        when(servicoRepository.existsById(1)).thenReturn(false);

        assertThrows(
                ObjetoNaoEncontradoException.class,
                () -> servicoService.atualizarServico(1, servico)
        );

        verify(servicoRepository, never())
                .existsByTipoServicoAndIdServicoNot(any(), any());
        verify(servicoRepository, never()).save(any(Servico.class));
    }

    @Test
    void deveLancarExcecaoQuandoTipoServicoJaEstiverEmUsoNaAtualizacao() {
        Servico servico = new Servico();

        when(servicoRepository.existsById(1)).thenReturn(true);
        when(servicoRepository.existsByTipoServicoAndIdServicoNot(
                servico.getTipoServico(), 1
        )).thenReturn(true);

        assertThrows(
                ObjetoDuplicadoException.class,
                () -> servicoService.atualizarServico(1, servico)
        );

        verify(servicoRepository).existsById(1);
        verify(servicoRepository).existsByTipoServicoAndIdServicoNot(
                servico.getTipoServico(), 1
        );
        verify(servicoRepository, never()).save(any(Servico.class));
    }
}