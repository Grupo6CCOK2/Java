
package com.school.sptech.HaxaBack.service;

import com.school.sptech.HaxaBack.entity.Agendamento;
import com.school.sptech.HaxaBack.entity.Cliente;
import com.school.sptech.HaxaBack.entity.Dependente;
import com.school.sptech.HaxaBack.entity.Funcionario;
import com.school.sptech.HaxaBack.entity.Servico;
import com.school.sptech.HaxaBack.repository.AgendamentoRepository;
import com.school.sptech.HaxaBack.repository.ClienteRepository;
import com.school.sptech.HaxaBack.repository.DependenteRepository;
import com.school.sptech.HaxaBack.repository.FuncionarioRepository;
import com.school.sptech.HaxaBack.repository.ItemServicoRepository;
import com.school.sptech.HaxaBack.repository.ServicoRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AgendamentoServiceTest {

    @Mock
    private AgendamentoRepository agendamentoRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private FuncionarioRepository funcionarioRepository;

    @Mock
    private DependenteRepository dependenteRepository;

    @Mock
    private ServicoRepository servicoRepository;

    @Mock
    private ItemServicoRepository itemServicoRepository;

    @InjectMocks
    private AgendamentoService agendamentoService;

    @Test
    void deveBuscarAgendamentos() {
        List<Agendamento> agendamentos = new ArrayList<>();
        agendamentos.add(new Agendamento());

        when(agendamentoRepository.findAll()).thenReturn(agendamentos);

        List<Agendamento> resultado = agendamentoService.buscar();

        if (!resultado.isEmpty()) {
            assertEquals(1, resultado.size());
        } else {
            fail("A lista deveria possuir agendamentos");
        }
    }

    @Test
    void deveBuscarListaVaziaDeAgendamentos() {
        when(agendamentoRepository.findAll()).thenReturn(new ArrayList<>());

        List<Agendamento> resultado = agendamentoService.buscar();

        if (resultado.isEmpty()) {
            assertTrue(resultado.isEmpty());
        } else {
            fail("A lista deveria estar vazia");
        }
    }

    @Test
    void deveBuscarAgendamentoPorId() {
        Agendamento agendamento = new Agendamento();

        when(agendamentoRepository.findById(1))
                .thenReturn(Optional.of(agendamento));

        Agendamento resultado = agendamentoService.buscarPorId(1);

        if (resultado != null) {
            assertEquals(agendamento, resultado);
        } else {
            fail("Agendamento deveria ter sido encontrado");
        }
    }

    @Test
    void deveLancarExcecaoQuandoAgendamentoNaoForEncontrado() {
        when(agendamentoRepository.findById(1))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> agendamentoService.buscarPorId(1));
    }

    @Test
    void deveCadastrarAgendamentoSemDependente() {
        Agendamento agendamento = new Agendamento();
        Servico servico = new Servico();
        servico.setValor(BigDecimal.valueOf(50));

        when(clienteRepository.findById(1)).thenReturn(Optional.of(new Cliente()));
        when(funcionarioRepository.findById(2)).thenReturn(Optional.of(new Funcionario()));
        when(servicoRepository.findById(3)).thenReturn(Optional.of(servico));
        when(agendamentoRepository.existsByDataAndHorarioAndFuncionarioIdAndStatusNot(
                any(), any(), eq(2), any())).thenReturn(false);
        when(agendamentoRepository.save(agendamento)).thenReturn(agendamento);
        when(itemServicoRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Agendamento resultado = agendamentoService.cadastrar(
                agendamento, 1, 2, null, List.of(3));

        if (resultado != null) {
            assertNotNull(resultado);
        } else {
            fail("Agendamento não foi cadastrado");
        }

        verify(dependenteRepository, never())
                .findByIdDependentesAndUsuarioId(anyInt(), anyInt());
    }

    @Test
    void deveCadastrarAgendamentoComDependente() {
        Agendamento agendamento = new Agendamento();
        Dependente dependente = new Dependente();
        Servico servico = new Servico();
        servico.setValor(BigDecimal.valueOf(50));

        when(clienteRepository.findById(1)).thenReturn(Optional.of(new Cliente()));
        when(funcionarioRepository.findById(2)).thenReturn(Optional.of(new Funcionario()));
        when(dependenteRepository.findByIdDependentesAndUsuarioId(4, 1))
                .thenReturn(Optional.of(dependente));
        when(servicoRepository.findById(3)).thenReturn(Optional.of(servico));
        when(agendamentoRepository.existsByDataAndHorarioAndFuncionarioIdAndStatusNot(
                any(), any(), eq(2), any())).thenReturn(false);
        when(agendamentoRepository.save(agendamento)).thenReturn(agendamento);
        when(itemServicoRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Agendamento resultado = agendamentoService.cadastrar(
                agendamento, 1, 2, 4, List.of(3));

        assertNotNull(resultado);
        verify(dependenteRepository)
                .findByIdDependentesAndUsuarioId(4, 1);
    }

    @Test
    void deveLancarExcecaoQuandoClienteNaoForEncontradoNoCadastro() {
        Agendamento agendamento = new Agendamento();

        when(clienteRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
                agendamentoService.cadastrar(agendamento, 1, 2, null, List.of(3)));

        verify(funcionarioRepository, never()).findById(anyInt());
    }

    @Test
    void deveLancarExcecaoQuandoFuncionarioNaoForEncontradoNoCadastro() {
        Agendamento agendamento = new Agendamento();

        when(clienteRepository.findById(1)).thenReturn(Optional.of(new Cliente()));
        when(funcionarioRepository.findById(2)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
                agendamentoService.cadastrar(agendamento, 1, 2, null, List.of(3)));

        verify(servicoRepository, never()).findById(anyInt());
    }

    @Test
    void deveLancarExcecaoQuandoDependenteNaoPertencerAoCliente() {
        Agendamento agendamento = new Agendamento();

        when(clienteRepository.findById(1)).thenReturn(Optional.of(new Cliente()));
        when(funcionarioRepository.findById(2)).thenReturn(Optional.of(new Funcionario()));
        when(dependenteRepository.findByIdDependentesAndUsuarioId(4, 1))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
                agendamentoService.cadastrar(agendamento, 1, 2, 4, List.of(3)));

        verify(servicoRepository, never()).findById(anyInt());
    }

    @Test
    void deveLancarExcecaoQuandoServicoNaoForEncontradoNoCadastro() {
        Agendamento agendamento = new Agendamento();

        when(clienteRepository.findById(1)).thenReturn(Optional.of(new Cliente()));
        when(funcionarioRepository.findById(2)).thenReturn(Optional.of(new Funcionario()));
        when(servicoRepository.findById(3)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
                agendamentoService.cadastrar(agendamento, 1, 2, null, List.of(3)));

        verify(agendamentoRepository, never()).save(any());
    }

    @Test
    void deveCadastrarAgendamentoComListaVaziaDeServicos() {
        Agendamento agendamento = new Agendamento();

        when(clienteRepository.findById(1)).thenReturn(Optional.of(new Cliente()));
        when(funcionarioRepository.findById(2)).thenReturn(Optional.of(new Funcionario()));
        when(agendamentoRepository.existsByDataAndHorarioAndFuncionarioIdAndStatusNot(
                any(), any(), eq(2), any())).thenReturn(false);
        when(agendamentoRepository.save(agendamento)).thenReturn(agendamento);
        when(itemServicoRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Agendamento resultado = agendamentoService.cadastrar(
                agendamento, 1, 2, null, List.of());

        if (resultado != null) {
            assertNotNull(resultado);
        } else {
            fail("Agendamento não foi cadastrado");
        }

        verify(servicoRepository, never()).findById(anyInt());
    }

    @Test
    void deveCadastrarAgendamentoComVariosServicos() {
        Agendamento agendamento = new Agendamento();
        Servico servico1 = new Servico();
        Servico servico2 = new Servico();

        servico1.setValor(BigDecimal.valueOf(50));
        servico2.setValor(BigDecimal.valueOf(80));

        when(clienteRepository.findById(1)).thenReturn(Optional.of(new Cliente()));
        when(funcionarioRepository.findById(2)).thenReturn(Optional.of(new Funcionario()));
        when(servicoRepository.findById(3)).thenReturn(Optional.of(servico1));
        when(servicoRepository.findById(4)).thenReturn(Optional.of(servico2));
        when(agendamentoRepository.existsByDataAndHorarioAndFuncionarioIdAndStatusNot(
                any(), any(), eq(2), any())).thenReturn(false);
        when(agendamentoRepository.save(agendamento)).thenReturn(agendamento);
        when(itemServicoRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Agendamento resultado = agendamentoService.cadastrar(
                agendamento, 1, 2, null, List.of(3, 4));

        assertNotNull(resultado);
        verify(servicoRepository).findById(3);
        verify(servicoRepository).findById(4);
    }

    @Test
    void deveIgnorarServicosDuplicadosNoCadastro() {
        Agendamento agendamento = new Agendamento();
        Servico servico = new Servico();
        servico.setValor(BigDecimal.valueOf(50));

        when(clienteRepository.findById(1)).thenReturn(Optional.of(new Cliente()));
        when(funcionarioRepository.findById(2)).thenReturn(Optional.of(new Funcionario()));
        when(servicoRepository.findById(3)).thenReturn(Optional.of(servico));
        when(agendamentoRepository.existsByDataAndHorarioAndFuncionarioIdAndStatusNot(
                any(), any(), eq(2), any())).thenReturn(false);
        when(agendamentoRepository.save(agendamento)).thenReturn(agendamento);
        when(itemServicoRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Agendamento resultado = agendamentoService.cadastrar(
                agendamento, 1, 2, null, List.of(3, 3, 3));

        assertNotNull(resultado);
        verify(servicoRepository, times(1)).findById(3);
    }

    @Test
    void deveLancarExcecaoQuandoHorarioEstiverOcupadoNoCadastro() {
        Agendamento agendamento = new Agendamento();
        Servico servico = new Servico();
        servico.setValor(BigDecimal.valueOf(50));

        when(clienteRepository.findById(1)).thenReturn(Optional.of(new Cliente()));
        when(funcionarioRepository.findById(2)).thenReturn(Optional.of(new Funcionario()));
        when(servicoRepository.findById(3)).thenReturn(Optional.of(servico));
        when(agendamentoRepository.existsByDataAndHorarioAndFuncionarioIdAndStatusNot(
                any(), any(), eq(2), any())).thenReturn(true);

        assertThrows(RuntimeException.class, () ->
                agendamentoService.cadastrar(agendamento, 1, 2, null, List.of(3)));

        verify(agendamentoRepository, never()).save(any());
    }

    @Test
    void deveAtualizarAgendamentoSemDependente() {
        Agendamento agendamento = new Agendamento();
        Servico servico = new Servico();
        servico.setValor(BigDecimal.valueOf(50));

        when(agendamentoRepository.existsById(1)).thenReturn(true);
        when(clienteRepository.findById(1)).thenReturn(Optional.of(new Cliente()));
        when(funcionarioRepository.findById(2)).thenReturn(Optional.of(new Funcionario()));
        when(servicoRepository.findById(3)).thenReturn(Optional.of(servico));
        when(agendamentoRepository.existsByDataAndHorarioAndFuncionarioIdAndStatusNotAndIdNot(
                any(), any(), eq(2), any(), eq(1))).thenReturn(false);
        when(agendamentoRepository.save(agendamento)).thenReturn(agendamento);
        when(itemServicoRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Agendamento resultado = agendamentoService.atualizar(
                1, agendamento, 1, 2, null, List.of(3));

        assertNotNull(resultado);
        verify(dependenteRepository, never())
                .findByIdDependentesAndUsuarioId(anyInt(), anyInt());
    }

    @Test
    void deveAtualizarAgendamentoComDependente() {
        Agendamento agendamento = new Agendamento();
        Dependente dependente = new Dependente();
        Servico servico = new Servico();
        servico.setValor(BigDecimal.valueOf(50));

        when(agendamentoRepository.existsById(1)).thenReturn(true);
        when(clienteRepository.findById(1)).thenReturn(Optional.of(new Cliente()));
        when(funcionarioRepository.findById(2)).thenReturn(Optional.of(new Funcionario()));
        when(dependenteRepository.findByIdDependentesAndUsuarioId(4, 1))
                .thenReturn(Optional.of(dependente));
        when(servicoRepository.findById(3)).thenReturn(Optional.of(servico));
        when(agendamentoRepository.existsByDataAndHorarioAndFuncionarioIdAndStatusNotAndIdNot(
                any(), any(), eq(2), any(), eq(1))).thenReturn(false);
        when(agendamentoRepository.save(agendamento)).thenReturn(agendamento);
        when(itemServicoRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Agendamento resultado = agendamentoService.atualizar(
                1, agendamento, 1, 2, 4, List.of(3));

        assertNotNull(resultado);
        verify(dependenteRepository)
                .findByIdDependentesAndUsuarioId(4, 1);
    }

    @Test
    void deveLancarExcecaoQuandoAgendamentoNaoExistirNaAtualizacao() {
        Agendamento agendamento = new Agendamento();

        when(agendamentoRepository.existsById(1)).thenReturn(false);
        when(clienteRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
                agendamentoService.atualizar(1, agendamento, 1, 2, null, List.of(3)));

        verify(funcionarioRepository, never()).findById(anyInt());
    }

    @Test
    void deveLancarExcecaoQuandoClienteNaoForEncontradoNaAtualizacao() {
        Agendamento agendamento = new Agendamento();

        when(agendamentoRepository.existsById(1)).thenReturn(true);
        when(clienteRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
                agendamentoService.atualizar(1, agendamento, 1, 2, null, List.of(3)));

        verify(funcionarioRepository, never()).findById(anyInt());
    }

    @Test
    void deveLancarExcecaoQuandoFuncionarioNaoForEncontradoNaAtualizacao() {
        Agendamento agendamento = new Agendamento();

        when(agendamentoRepository.existsById(1)).thenReturn(true);
        when(clienteRepository.findById(1)).thenReturn(Optional.of(new Cliente()));
        when(funcionarioRepository.findById(2)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
                agendamentoService.atualizar(1, agendamento, 1, 2, null, List.of(3)));

        verify(servicoRepository, never()).findById(anyInt());
    }

    @Test
    void deveLancarExcecaoQuandoDependenteNaoPertencerAoClienteNaAtualizacao() {
        Agendamento agendamento = new Agendamento();

        when(agendamentoRepository.existsById(1)).thenReturn(true);
        when(clienteRepository.findById(1)).thenReturn(Optional.of(new Cliente()));
        when(funcionarioRepository.findById(2)).thenReturn(Optional.of(new Funcionario()));
        when(dependenteRepository.findByIdDependentesAndUsuarioId(4, 1))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
                agendamentoService.atualizar(1, agendamento, 1, 2, 4, List.of(3)));

        verify(servicoRepository, never()).findById(anyInt());
    }

    @Test
    void deveLancarExcecaoQuandoServicoNaoForEncontradoNaAtualizacao() {
        Agendamento agendamento = new Agendamento();

        when(agendamentoRepository.existsById(1)).thenReturn(true);
        when(clienteRepository.findById(1)).thenReturn(Optional.of(new Cliente()));
        when(funcionarioRepository.findById(2)).thenReturn(Optional.of(new Funcionario()));
        when(servicoRepository.findById(3)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
                agendamentoService.atualizar(1, agendamento, 1, 2, null, List.of(3)));

        verify(agendamentoRepository, never()).save(any());
    }

    @Test
    void deveLancarExcecaoQuandoHorarioEstiverOcupadoNaAtualizacao() {
        Agendamento agendamento = new Agendamento();
        Servico servico = new Servico();
        servico.setValor(BigDecimal.valueOf(50));

        when(agendamentoRepository.existsById(1)).thenReturn(true);
        when(clienteRepository.findById(1)).thenReturn(Optional.of(new Cliente()));
        when(funcionarioRepository.findById(2)).thenReturn(Optional.of(new Funcionario()));
        when(servicoRepository.findById(3)).thenReturn(Optional.of(servico));
        when(agendamentoRepository.existsByDataAndHorarioAndFuncionarioIdAndStatusNotAndIdNot(
                any(), any(), eq(2), any(), eq(1))).thenReturn(true);

        assertThrows(RuntimeException.class, () ->
                agendamentoService.atualizar(1, agendamento, 1, 2, null, List.of(3)));

        verify(agendamentoRepository, never()).save(any());
    }

    @Test
    void deveAtualizarAgendamentoComListaVaziaDeServicos() {
        Agendamento agendamento = new Agendamento();

        when(agendamentoRepository.existsById(1)).thenReturn(true);
        when(clienteRepository.findById(1)).thenReturn(Optional.of(new Cliente()));
        when(funcionarioRepository.findById(2)).thenReturn(Optional.of(new Funcionario()));
        when(agendamentoRepository.existsByDataAndHorarioAndFuncionarioIdAndStatusNotAndIdNot(
                any(), any(), eq(2), any(), eq(1))).thenReturn(false);
        when(agendamentoRepository.save(agendamento)).thenReturn(agendamento);
        when(itemServicoRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Agendamento resultado = agendamentoService.atualizar(
                1, agendamento, 1, 2, null, List.of());

        assertNotNull(resultado);
        verify(servicoRepository, never()).findById(anyInt());
    }

    @Test
    void deveDeletarAgendamentoExistente() {
        when(agendamentoRepository.existsById(1)).thenReturn(true);

        agendamentoService.deletar(1);

        verify(itemServicoRepository).deleteByAgendamentoId(1);
        verify(itemServicoRepository).flush();
        verify(agendamentoRepository).deleteById(1);
    }

    @Test
    void deveLancarExcecaoAoDeletarAgendamentoInexistente() {
        when(agendamentoRepository.existsById(1)).thenReturn(false);

        assertThrows(RuntimeException.class,
                () -> agendamentoService.deletar(1));

        verify(itemServicoRepository, never()).deleteByAgendamentoId(anyInt());
        verify(agendamentoRepository, never()).deleteById(anyInt());
    }
}
