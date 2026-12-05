package com.school.sptech.HaxaBack.mapper;

import com.school.sptech.HaxaBack.dto.*;
import com.school.sptech.HaxaBack.entity.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MapperTest {

    @Test
    void deveMapearAgendamentoDeEntradaESaidaComRelacionamentos() {
        AgendamentoRequestDto request = new AgendamentoRequestDto(
                LocalDate.of(2030, 1, 15), LocalTime.of(14, 30), 1, 2, 3, List.of(4));
        Agendamento entity = AgendamentoMapper.toEntity(request);

        assertNull(AgendamentoMapper.toEntity(null));
        assertEquals(request.getData(), entity.getData());
        assertEquals(request.getHorario(), entity.getHorario());

        Cliente cliente = new Cliente(1, "Ana", "Oliveira", "11999999999", "ana@email.com",
                "hash", true, LocalDate.of(1990, 2, 3), LocalDateTime.now(), 0);
        Cliente usuarioFuncionario = new Cliente(10, "João", "Lima", "11888888888",
                "joao@email.com", "hash", true, LocalDate.of(1980, 1, 1), LocalDateTime.now(), 1);
        Funcionario funcionario = new Funcionario(2, usuarioFuncionario);
        Dependente dependente = new Dependente(3, 1, "Bia", "Filha", cliente);
        Servico servico = new Servico();
        servico.setIdServico(4);
        servico.setTipoServico("Corte");
        Agendamento agendamento = new Agendamento(7, request.getData(), request.getHorario(),
                StatusAgendamento.Pendente, cliente, funcionario, dependente);
        agendamento.setItensServico(List.of(new ItemServico(agendamento, servico, new BigDecimal("25.50"))));

        AgendamentoResponseDto response = AgendamentoMapper.toResponse(agendamento);
        assertEquals(7, response.getId());
        assertEquals("Ana", response.getCliente().getNome());
        assertEquals("João", response.getFuncionario().getNome());
        assertEquals("Bia", response.getDependente().getNome());
        assertEquals("Corte", response.getItensServico().get(0).getTipoServico());
        assertEquals(new BigDecimal("25.50"), response.getItensServico().get(0).getPrecoUnitario());
        assertNull(AgendamentoMapper.toResponse((Agendamento) null));
        assertEquals(1, AgendamentoMapper.toResponse(List.of(agendamento)).size());
    }

    @Test
    void deveMapearAgendamentoSemRelacionamentosOpcionais() {
        Agendamento agendamento = new Agendamento(1, LocalDate.of(2030, 1, 1),
                LocalTime.of(9, 0), StatusAgendamento.Pendente, null, null, null);
        agendamento.setItensServico(null);

        AgendamentoResponseDto response = AgendamentoMapper.toResponse(agendamento);

        assertNull(response.getCliente());
        assertNull(response.getFuncionario());
        assertNull(response.getDependente());
        assertTrue(response.getItensServico().isEmpty());

        Funcionario funcionarioSemUsuario = new Funcionario(2, null);
        agendamento.setFuncionario(funcionarioSemUsuario);
        assertNull(AgendamentoMapper.toResponse(agendamento).getFuncionario().getNome());

        ItemServico itemSemServico = new ItemServico();
        itemSemServico.setPrecoUnitario(new BigDecimal("10.00"));
        agendamento.setItensServico(List.of(itemSemServico));
        assertNull(AgendamentoMapper.toResponse(agendamento).getItensServico().get(0).getIdServico());
    }

    @Test
    void deveMapearClienteDeEntradaSaidaESessao() {
        ClienteRequestDto request = new ClienteRequestDto("Ana", "Silva", "11999999999",
                "ana@email.com", "Senha123", true, LocalDate.of(1990, 1, 1), LocalDateTime.now(), 2);
        Cliente cliente = ClienteMapper.toEntity(request);
        assertNull(ClienteMapper.toEntity(null));
        assertEquals(0, cliente.getTipoUsuario());
        assertEquals("Ana", cliente.getNome());
        assertEquals(cliente.getEmail(), ClienteMapper.of(request).getEmail());

        ClienteLoginDto credenciais = new ClienteLoginDto();
        credenciais.setEmail("ana@email.com");
        credenciais.setSenha("Senha123");
        Cliente login = ClienteMapper.of(credenciais);
        assertEquals("ana@email.com", login.getEmail());
        assertEquals("Senha123", login.getSenha());

        cliente.setId(8);
        ClienteTokenDto token = ClienteMapper.of(cliente, "jwt");
        assertEquals(8, token.getUserId());
        assertEquals("jwt", token.getToken());
        ClienteSessaoDto sessao = ClienteMapper.ofSessao(token);
        assertEquals(token.getEmail(), sessao.getEmail());

        ClienteResponseDto response = ClienteMapper.toResponseDto(cliente);
        assertEquals(cliente.getTipoUsuario(), response.getTipoUsuario());
        assertNull(ClienteMapper.toResponseDto((Cliente) null));
        assertEquals(1, ClienteMapper.toResponseDto(List.of(cliente)).size());
        assertEquals("Ana", ClienteMapper.of(cliente).getNome());
    }

    @Test
    void deveMapearServicoDependenteEFuncionario() {
        ServicoRequestDto servicoRequest = new ServicoRequestDto();
        servicoRequest.setTipoServico("Barba");
        servicoRequest.setValor(new BigDecimal("30.00"));
        Servico servico = ServicoMapper.toEntity(servicoRequest);
        servico.setIdServico(5);
        assertNull(ServicoMapper.toEntity(null));
        assertEquals("Barba", servico.getTipoServico());
        assertEquals(5, ServicoMapper.toDto(servico).getIdServico());
        assertNull(ServicoMapper.toDto(null));

        DependenteRequestDto dependenteRequest = new DependenteRequestDto("Lucas", "Filho", 8);
        Dependente dependente = DependenteMapper.toEntity(dependenteRequest);
        dependente.setIdDependentes(2);
        assertNull(DependenteMapper.toEntity(null));
        assertEquals("Lucas", DependenteMapper.toResponse(dependente).getNome());
        assertNull(DependenteMapper.toResponse((Dependente) null));
        assertEquals(1, DependenteMapper.toResponse(List.of(dependente)).size());

        FuncionarioRequestDto funcionarioRequest = new FuncionarioRequestDto();
        funcionarioRequest.setNome("Fred");
        funcionarioRequest.setSobrenome("Santos");
        funcionarioRequest.setTelefone("11999999999");
        funcionarioRequest.setEmail("fred@email.com");
        funcionarioRequest.setSenha("Senha123");
        funcionarioRequest.setAtivo(true);
        funcionarioRequest.setDataNascimento(LocalDate.of(1980, 1, 1));
        Cliente usuario = FuncionarioMapper.toUsuario(funcionarioRequest);
        assertEquals(1, usuario.getTipoUsuario());
        Funcionario funcionario = new Funcionario(3, usuario);
        assertEquals("Fred", FuncionarioMapper.toResponse(funcionario).getNome());
        assertNull(FuncionarioMapper.toResponse(new Funcionario(4, null)).getNome());
    }

    @Test
    void deveMapearAssociacaoDeServicoEFuncionario() {
        ServicoFuncRequestDto request = new ServicoFuncRequestDto(2, 5, LocalTime.of(0, 45));
        ServicoFunc associacao = ServicoFuncMapper.toEntity(request);
        assertNull(ServicoFuncMapper.toEntity(null));
        assertEquals(LocalTime.of(0, 45), associacao.getTempoDuracao());

        Cliente usuario = new Cliente();
        usuario.setNome("Fred");
        usuario.setSobrenome("Santos");
        Funcionario funcionario = new Funcionario(2, usuario);
        Servico servico = new Servico();
        servico.setTipoServico("Corte");
        ServicoFunc completa = new ServicoFunc(funcionario, servico, LocalTime.of(0, 45));
        ServicoFuncResponseDto response = ServicoFuncMapper.toResponse(completa);
        assertEquals("Fred", response.getFuncionario().getNome());
        assertEquals("Corte", response.getServico().getTipoServico());
        assertNull(ServicoFuncMapper.toResponse((ServicoFunc) null));
        assertEquals(1, ServicoFuncMapper.toResponse(List.of(completa)).size());
    }
}
