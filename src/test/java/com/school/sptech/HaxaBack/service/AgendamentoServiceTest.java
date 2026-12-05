
package com.school.sptech.HaxaBack.service;

import com.school.sptech.HaxaBack.entity.Agendamento;
import com.school.sptech.HaxaBack.entity.Cliente;
import com.school.sptech.HaxaBack.entity.Dependente;
import com.school.sptech.HaxaBack.entity.Funcionario;
import com.school.sptech.HaxaBack.entity.Servico;
import com.school.sptech.HaxaBack.entity.ServicoFunc;
import com.school.sptech.HaxaBack.repository.AgendamentoRepository;
import com.school.sptech.HaxaBack.repository.ClienteRepository;
import com.school.sptech.HaxaBack.repository.DependenteRepository;
import com.school.sptech.HaxaBack.repository.FuncionarioRepository;
import com.school.sptech.HaxaBack.repository.ItemServicoRepository;
import com.school.sptech.HaxaBack.repository.ServicoRepository;
import com.school.sptech.HaxaBack.repository.ServicoFuncRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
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

    @Mock
    private ServicoFuncRepository servicoFuncRepository;

    @Mock
    private EstrategiaConflitoAgenda estrategiaConflitoAgenda;

    @InjectMocks
    private AgendamentoService agendamentoService;

    @BeforeEach
    void configurarEstrategiasEstrategiasEDuracoes() {
        ServicoFunc servico3 = new ServicoFunc();
        servico3.setServicoId(3);
        servico3.setTempoDuracao(LocalTime.of(0, 30));
        ServicoFunc servico4 = new ServicoFunc();
        servico4.setServicoId(4);
        servico4.setTempoDuracao(LocalTime.of(0, 30));
        lenient().when(servicoFuncRepository.findAllByFuncionario(any()))
                .thenReturn(List.of(servico3, servico4));
        lenient().when(estrategiaConflitoAgenda.conflita(any(), any(), any(), any()))
                .thenReturn(false);
        Agendamento existente = novoAgendamento();
        existente.setId(1);
        existente.setStatus(com.school.sptech.HaxaBack.entity.StatusAgendamento.Pendente);
        lenient().when(agendamentoRepository.findById(1)).thenReturn(Optional.of(existente));
        lenient().when(agendamentoRepository.save(any(Agendamento.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    private Agendamento novoAgendamento() {
        Agendamento agendamento = new Agendamento();
        agendamento.setData(LocalDate.of(2030, 1, 15));
        agendamento.setHorario(LocalTime.of(9, 0));
        return agendamento;
    }

    @Test
    void deveConfirmarAgendamentoPendente() {
        Agendamento resultado = agendamentoService.atualizarStatus(
                1, com.school.sptech.HaxaBack.entity.StatusAgendamento.Confirmado);

        assertEquals(com.school.sptech.HaxaBack.entity.StatusAgendamento.Confirmado, resultado.getStatus());
        verify(agendamentoRepository).save(resultado);
    }

    @Test
    void deveImpedirConclusaoDiretaDeAgendamentoPendente() {
        assertThrows(org.springframework.web.server.ResponseStatusException.class, () -> agendamentoService.atualizarStatus(
                1, com.school.sptech.HaxaBack.entity.StatusAgendamento.Concluido));

        verify(agendamentoRepository, never()).save(any());
    }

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
        Agendamento agendamento = novoAgendamento();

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
        Agendamento agendamento = novoAgendamento();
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
            assertEquals(com.school.sptech.HaxaBack.entity.StatusAgendamento.Pendente, resultado.getStatus());
        } else {
            fail("Agendamento não foi cadastrado");
        }

        verify(dependenteRepository, never())
                .findByIdDependentesAndUsuarioId(anyInt(), anyInt());
    }

    @Test
    void deveCadastrarAgendamentoComDependente() {
        Agendamento agendamento = novoAgendamento();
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
        Agendamento agendamento = novoAgendamento();

        when(clienteRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
                agendamentoService.cadastrar(agendamento, 1, 2, null, List.of(3)));

        verify(funcionarioRepository, never()).findById(anyInt());
    }

    @Test
    void deveLancarExcecaoQuandoFuncionarioNaoForEncontradoNoCadastro() {
        Agendamento agendamento = novoAgendamento();

        when(clienteRepository.findById(1)).thenReturn(Optional.of(new Cliente()));
        when(funcionarioRepository.findById(2)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
                agendamentoService.cadastrar(agendamento, 1, 2, null, List.of(3)));

        verify(servicoRepository, never()).findById(anyInt());
    }

    @Test
    void deveLancarExcecaoQuandoDependenteNaoPertencerAoCliente() {
        Agendamento agendamento = novoAgendamento();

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
        Agendamento agendamento = novoAgendamento();

        when(clienteRepository.findById(1)).thenReturn(Optional.of(new Cliente()));
        when(funcionarioRepository.findById(2)).thenReturn(Optional.of(new Funcionario()));
        when(servicoRepository.findById(3)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
                agendamentoService.cadastrar(agendamento, 1, 2, null, List.of(3)));

        verify(agendamentoRepository, never()).save(any());
    }

    @Test
    void deveCadastrarAgendamentoComListaVaziaDeServicos() {
        Agendamento agendamento = novoAgendamento();

        when(clienteRepository.findById(1)).thenReturn(Optional.of(new Cliente()));
        when(funcionarioRepository.findById(2)).thenReturn(Optional.of(new Funcionario()));
        assertThrows(org.springframework.web.server.ResponseStatusException.class, () ->
                agendamentoService.cadastrar(agendamento, 1, 2, null, List.of()));

        verify(servicoRepository, never()).findById(anyInt());
        verify(agendamentoRepository, never()).save(any());
    }

    @Test
    void deveCadastrarAgendamentoComVariosServicos() {
        Agendamento agendamento = novoAgendamento();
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
        Agendamento agendamento = novoAgendamento();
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
        Agendamento agendamento = novoAgendamento();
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
        Agendamento agendamento = novoAgendamento();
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
        Agendamento agendamento = novoAgendamento();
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
        Agendamento agendamento = novoAgendamento();

        when(agendamentoRepository.existsById(1)).thenReturn(false);
        when(clienteRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
                agendamentoService.atualizar(1, agendamento, 1, 2, null, List.of(3)));

        verify(funcionarioRepository, never()).findById(anyInt());
    }

    @Test
    void deveLancarExcecaoQuandoClienteNaoForEncontradoNaAtualizacao() {
        Agendamento agendamento = novoAgendamento();

        when(agendamentoRepository.existsById(1)).thenReturn(true);
        when(clienteRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
                agendamentoService.atualizar(1, agendamento, 1, 2, null, List.of(3)));

        verify(funcionarioRepository, never()).findById(anyInt());
    }

    @Test
    void deveLancarExcecaoQuandoFuncionarioNaoForEncontradoNaAtualizacao() {
        Agendamento agendamento = novoAgendamento();

        when(agendamentoRepository.existsById(1)).thenReturn(true);
        when(clienteRepository.findById(1)).thenReturn(Optional.of(new Cliente()));
        when(funcionarioRepository.findById(2)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
                agendamentoService.atualizar(1, agendamento, 1, 2, null, List.of(3)));

        verify(servicoRepository, never()).findById(anyInt());
    }

    @Test
    void deveLancarExcecaoQuandoDependenteNaoPertencerAoClienteNaAtualizacao() {
        Agendamento agendamento = novoAgendamento();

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
        Agendamento agendamento = novoAgendamento();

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
        Agendamento agendamento = novoAgendamento();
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
        Agendamento agendamento = novoAgendamento();

        when(agendamentoRepository.existsById(1)).thenReturn(true);
        when(clienteRepository.findById(1)).thenReturn(Optional.of(new Cliente()));
        when(funcionarioRepository.findById(2)).thenReturn(Optional.of(new Funcionario()));
        assertThrows(org.springframework.web.server.ResponseStatusException.class, () ->
                agendamentoService.atualizar(1, agendamento, 1, 2, null, List.of()));
        verify(servicoRepository, never()).findById(anyInt());
        verify(agendamentoRepository, never()).save(any());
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
