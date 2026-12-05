package com.school.sptech.HaxaBack.service;

import com.school.sptech.HaxaBack.entity.Cliente;
import com.school.sptech.HaxaBack.entity.Dependente;
import com.school.sptech.HaxaBack.exception.ObjetoNaoEncontradoException;
import com.school.sptech.HaxaBack.repository.ClienteRepository;
import com.school.sptech.HaxaBack.repository.DependenteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DependenteServiceTest {

    @Mock
    private DependenteRepository dependenteRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @InjectMocks
    private DependenteService dependenteService;

    @Test
    void deveListarDependentesPorUsuario() {
        List<Dependente> dependentes = new ArrayList<>();

        Dependente dependente1 = new Dependente();
        dependente1.setIdDependentes(1);
        dependente1.setNome("Lucas Silva");
        dependente1.setParentesco("Filho");
        dependente1.setUsuarioId(1);

        Dependente dependente2 = new Dependente();
        dependente2.setIdDependentes(2);
        dependente2.setNome("Laura Silva");
        dependente2.setParentesco("Filha");
        dependente2.setUsuarioId(1);

        dependentes.add(dependente1);
        dependentes.add(dependente2);

        when(clienteRepository.existsById(1)).thenReturn(true);
        when(dependenteRepository.findByUsuarioId(1)).thenReturn(dependentes);

        List<Dependente> resultado = dependenteService.listarPorUsuario(1);

        assertEquals(2, resultado.size());
        assertEquals("Lucas Silva", resultado.get(0).getNome());
        assertEquals("Laura Silva", resultado.get(1).getNome());

        verify(clienteRepository, times(1)).existsById(1);
        verify(dependenteRepository, times(1)).findByUsuarioId(1);
    }

    @Test
    void deveRetornarListaVaziaQuandoUsuarioNaoPossuirDependentes() {
        when(clienteRepository.existsById(1)).thenReturn(true);
        when(dependenteRepository.findByUsuarioId(1)).thenReturn(new ArrayList<>());

        List<Dependente> resultado = dependenteService.listarPorUsuario(1);

        assertTrue(resultado.isEmpty());

        verify(clienteRepository, times(1)).existsById(1);
        verify(dependenteRepository, times(1)).findByUsuarioId(1);
    }

    @Test
    void deveLancarExcecaoAoListarDependentesQuandoUsuarioNaoForEncontrado() {
        when(clienteRepository.existsById(99)).thenReturn(false);

        assertThrows(
                ObjetoNaoEncontradoException.class,
                () -> dependenteService.listarPorUsuario(99)
        );

        verify(clienteRepository, times(1)).existsById(99);
        verify(dependenteRepository, never()).findByUsuarioId(anyInt());
    }

    @Test
    void deveCadastrarDependente() {
        Cliente cliente = new Cliente();
        cliente.setId(1);

        Dependente dependente = new Dependente();
        dependente.setNome("Pedro Silva");
        dependente.setParentesco("Filho");

        when(clienteRepository.findById(1)).thenReturn(Optional.of(cliente));
        when(dependenteRepository.save(dependente)).thenReturn(dependente);

        Dependente resultado = dependenteService.cadastrar(dependente, 1);

        assertNotNull(resultado);
        assertEquals("Pedro Silva", resultado.getNome());
        assertEquals("Filho", resultado.getParentesco());
        assertEquals(1, resultado.getUsuarioId());
        assertEquals(cliente, resultado.getUsuario());

        verify(clienteRepository, times(1)).findById(1);
        verify(dependenteRepository, times(1)).save(dependente);
    }

    @Test
    void deveLancarExcecaoAoCadastrarDependenteQuandoUsuarioNaoForEncontrado() {
        Dependente dependente = new Dependente();
        dependente.setNome("Pedro Silva");
        dependente.setParentesco("Filho");

        when(clienteRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(
                ObjetoNaoEncontradoException.class,
                () -> dependenteService.cadastrar(dependente, 99)
        );

        verify(clienteRepository, times(1)).findById(99);
        verify(dependenteRepository, never()).save(any(Dependente.class));
    }
}
