package com.school.sptech.HaxaBack.dto;

import com.school.sptech.HaxaBack.entity.Cliente;
import com.school.sptech.HaxaBack.entity.StatusAgendamento;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DtoTest {

    @Test
    void deveLerEAlterarCamposDeAgendamento() {
        AgendamentoRequestDto request = new AgendamentoRequestDto();
        request.setData(LocalDate.of(2030, 1, 2));
        request.setHorario(LocalTime.of(10, 30));
        request.setFkUsuario(1);
        request.setFkFuncionario(2);
        request.setFkDependente(3);
        request.setServicosIds(List.of(4, 5));
        assertEquals(LocalDate.of(2030, 1, 2), request.getData());
        assertEquals(LocalTime.of(10, 30), request.getHorario());
        assertEquals(1, request.getFkUsuario());
        assertEquals(2, request.getFkFuncionario());
        assertEquals(3, request.getFkDependente());
        assertEquals(List.of(4, 5), request.getServicosIds());

        AgendamentoStatusRequestDto statusRequest = new AgendamentoStatusRequestDto();
        statusRequest.setStatus(StatusAgendamento.Confirmado);
        assertEquals(StatusAgendamento.Confirmado, statusRequest.getStatus());

        AgendamentoResponseDto.ClienteResponseDto cliente = new AgendamentoResponseDto.ClienteResponseDto();
        cliente.setId(1); cliente.setNome("Ana"); cliente.setSobrenome("Silva");
        cliente.setTelefone("11999999999"); cliente.setEmail("ana@email.com");
        assertEquals(1, cliente.getId()); assertEquals("Ana", cliente.getNome());
        assertEquals("Silva", cliente.getSobrenome()); assertEquals("11999999999", cliente.getTelefone());
        assertEquals("ana@email.com", cliente.getEmail());

        AgendamentoResponseDto.FuncionarioResponseDto funcionario = new AgendamentoResponseDto.FuncionarioResponseDto();
        funcionario.setId(2); funcionario.setUsuarioId(12); funcionario.setNome("Fred");
        funcionario.setSobrenome("Santos"); funcionario.setEmail("fred@email.com");
        assertEquals(2, funcionario.getId()); assertEquals(12, funcionario.getUsuarioId());
        assertEquals("Fred", funcionario.getNome()); assertEquals("Santos", funcionario.getSobrenome());
        assertEquals("fred@email.com", funcionario.getEmail());

        AgendamentoResponseDto.DependenteResponseDto dependente = new AgendamentoResponseDto.DependenteResponseDto();
        dependente.setIdDependentes(3); dependente.setNome("Bia"); dependente.setParentesco("Filha");
        assertEquals(3, dependente.getIdDependentes()); assertEquals("Bia", dependente.getNome());
        assertEquals("Filha", dependente.getParentesco());

        AgendamentoResponseDto.ItemServicoResponseDto item = new AgendamentoResponseDto.ItemServicoResponseDto();
        item.setIdServico(4); item.setTipoServico("Corte"); item.setPrecoUnitario(new BigDecimal("20.00"));
        assertEquals(4, item.getIdServico()); assertEquals("Corte", item.getTipoServico());
        assertEquals(new BigDecimal("20.00"), item.getPrecoUnitario());

        AgendamentoResponseDto response = new AgendamentoResponseDto();
        response.setId(9); response.setData(request.getData()); response.setHorario(request.getHorario());
        response.setStatus(StatusAgendamento.Pendente); response.setCliente(cliente);
        response.setFuncionario(funcionario); response.setDependente(dependente); response.setItensServico(List.of(item));
        assertEquals(9, response.getId()); assertEquals(request.getData(), response.getData());
        assertEquals(request.getHorario(), response.getHorario()); assertEquals(StatusAgendamento.Pendente, response.getStatus());
        assertSame(cliente, response.getCliente()); assertSame(funcionario, response.getFuncionario());
        assertSame(dependente, response.getDependente()); assertEquals(List.of(item), response.getItensServico());
    }

    @Test
    void deveLerEAlterarCamposDeCliente() {
        ClienteRequestDto request = new ClienteRequestDto();
        request.setNome("Ana"); request.setSobrenome("Silva"); request.setTelefone("11999999999");
        request.setEmail("ana@email.com"); request.setSenha("Senha123"); request.setAtivo(true);
        request.setDataNascimento(LocalDate.of(1990, 1, 1));
        request.setDataCadastro(LocalDateTime.of(2026, 1, 1, 10, 0)); request.setTipoUsuario(2);
        assertEquals("Ana", request.getNome()); assertEquals("Silva", request.getSobrenome());
        assertEquals("11999999999", request.getTelefone()); assertEquals("ana@email.com", request.getEmail());
        assertEquals("Senha123", request.getSenha()); assertTrue(request.getAtivo());
        assertEquals(LocalDate.of(1990, 1, 1), request.getDataNascimento());
        assertEquals(LocalDateTime.of(2026, 1, 1, 10, 0), request.getDataCadastro());
        assertEquals(2, request.getTipoUsuario());

        ClienteResponseDto response = new ClienteResponseDto();
        response.setId(1); response.setNome("Ana"); response.setSobrenome("Silva");
        response.setTelefone("11999999999"); response.setEmail("ana@email.com"); response.setAtivo(true);
        response.setDataNascimento(request.getDataNascimento()); response.setDataCadastro(request.getDataCadastro());
        response.setTipoUsuario(0);
        assertEquals(1, response.getId()); assertEquals("Ana", response.getNome());
        assertEquals("Silva", response.getSobrenome()); assertEquals("11999999999", response.getTelefone());
        assertEquals("ana@email.com", response.getEmail()); assertTrue(response.getAtivo());
        assertEquals(request.getDataNascimento(), response.getDataNascimento());
        assertEquals(request.getDataCadastro(), response.getDataCadastro()); assertEquals(0, response.getTipoUsuario());

        ClienteLoginDto login = new ClienteLoginDto();
        login.setEmail("ana@email.com"); login.setSenha("Senha123");
        assertEquals("ana@email.com", login.getEmail()); assertEquals("Senha123", login.getSenha());

        ClienteTokenDto token = new ClienteTokenDto();
        token.setUserId(1); token.setNome("Ana"); token.setEmail("ana@email.com"); token.setToken("jwt");
        assertEquals(1, token.getUserId()); assertEquals("Ana", token.getNome());
        assertEquals("ana@email.com", token.getEmail()); assertEquals("jwt", token.getToken());

        ClienteSessaoDto sessao = new ClienteSessaoDto();
        sessao.setUserId(1); sessao.setNome("Ana"); sessao.setEmail("ana@email.com");
        assertEquals(1, sessao.getUserId()); assertEquals("Ana", sessao.getNome());
        assertEquals("ana@email.com", sessao.getEmail());
    }

    @Test
    void deveLerEAlterarCamposDeDependenteEFuncionario() {
        DependenteRequestDto dependente = new DependenteRequestDto();
        dependente.setNome("Lucas"); dependente.setParentesco("Filho"); dependente.setFkUsuario(7);
        assertEquals("Lucas", dependente.getNome()); assertEquals("Filho", dependente.getParentesco());
        assertEquals(7, dependente.getFkUsuario());

        DependenteResponseDto dependenteResponse = new DependenteResponseDto();
        dependenteResponse.setIdDependentes(2); dependenteResponse.setNome("Lucas");
        dependenteResponse.setParentesco("Filho"); dependenteResponse.setFkUsuario(7);
        assertEquals(2, dependenteResponse.getIdDependentes()); assertEquals("Lucas", dependenteResponse.getNome());
        assertEquals("Filho", dependenteResponse.getParentesco()); assertEquals(7, dependenteResponse.getFkUsuario());

        FuncionarioRequestDto funcionario = new FuncionarioRequestDto();
        funcionario.setNome("Fred"); funcionario.setSobrenome("Santos"); funcionario.setTelefone("11999999999");
        funcionario.setEmail("fred@email.com"); funcionario.setSenha("Senha123"); funcionario.setAtivo(true);
        funcionario.setDataNascimento(LocalDate.of(1980, 1, 1));
        assertEquals("Fred", funcionario.getNome()); assertEquals("Santos", funcionario.getSobrenome());
        assertEquals("11999999999", funcionario.getTelefone()); assertEquals("fred@email.com", funcionario.getEmail());
        assertEquals("Senha123", funcionario.getSenha()); assertTrue(funcionario.getAtivo());
        assertEquals(LocalDate.of(1980, 1, 1), funcionario.getDataNascimento());

        FuncionarioResponseDto funcionarioResponse = new FuncionarioResponseDto();
        funcionarioResponse.setIdFuncionario(2); funcionarioResponse.setIdUsuario(7);
        funcionarioResponse.setNome("Fred"); funcionarioResponse.setSobrenome("Santos");
        funcionarioResponse.setTelefone("11999999999"); funcionarioResponse.setEmail("fred@email.com");
        funcionarioResponse.setAtivo(true); funcionarioResponse.setDataNascimento(funcionario.getDataNascimento());
        funcionarioResponse.setDataCadastro(LocalDateTime.of(2026, 1, 1, 10, 0));
        assertEquals(2, funcionarioResponse.getIdFuncionario()); assertEquals(7, funcionarioResponse.getIdUsuario());
        assertEquals("Fred", funcionarioResponse.getNome()); assertEquals("Santos", funcionarioResponse.getSobrenome());
        assertEquals("11999999999", funcionarioResponse.getTelefone()); assertEquals("fred@email.com", funcionarioResponse.getEmail());
        assertTrue(funcionarioResponse.getAtivo()); assertEquals(funcionario.getDataNascimento(), funcionarioResponse.getDataNascimento());
        assertEquals(LocalDateTime.of(2026, 1, 1, 10, 0), funcionarioResponse.getDataCadastro());
    }

    @Test
    void deveLerEAlterarCamposDeServicoEAssociacao() {
        ServicoRequestDto request = new ServicoRequestDto();
        request.setTipoServico("Corte"); request.setValor(new BigDecimal("40.00"));
        assertEquals("Corte", request.getTipoServico()); assertEquals(new BigDecimal("40.00"), request.getValor());

        ServicoResponseDto response = new ServicoResponseDto();
        response.setIdServico(5); response.setTipoServico("Corte"); response.setValor(new BigDecimal("40.00"));
        assertEquals(5, response.getIdServico()); assertEquals("Corte", response.getTipoServico());
        assertEquals(new BigDecimal("40.00"), response.getValor());

        ServicoFuncRequestDto associacao = new ServicoFuncRequestDto();
        associacao.setFuncionario(2); associacao.setServico(5); associacao.setTempoDuracao(LocalTime.of(0, 45));
        assertEquals(2, associacao.getFuncionario()); assertEquals(5, associacao.getServico());
        assertEquals(LocalTime.of(0, 45), associacao.getTempoDuracao());

        ServicoFuncResponseDto.FuncionarioResponseResumidoDto func = new ServicoFuncResponseDto.FuncionarioResponseResumidoDto();
        func.setNome("Fred"); func.setSobrenome("Santos");
        assertEquals("Fred", func.getNome()); assertEquals("Santos", func.getSobrenome());
        ServicoFuncResponseDto.ServicoResponseResumidoDto serv = new ServicoFuncResponseDto.ServicoResponseResumidoDto();
        serv.setTipoServico("Corte"); assertEquals("Corte", serv.getTipoServico());

        ServicoFuncResponseDto associacaoResponse = new ServicoFuncResponseDto();
        associacaoResponse.setTempoDuracao(LocalTime.of(0, 45));
        associacaoResponse.setFuncionario(func); associacaoResponse.setServico(serv);
        assertEquals(LocalTime.of(0, 45), associacaoResponse.getTempoDuracao());
        assertSame(func, associacaoResponse.getFuncionario()); assertSame(serv, associacaoResponse.getServico());
    }

    @Test
    void deveGerarAuthoritiesDeAcordoComTipoEEstadoDaConta() {
        Cliente cliente = new Cliente();
        cliente.setId(7); cliente.setNome("Ana"); cliente.setEmail("ana@email.com");
        cliente.setSenha("hash"); cliente.setAtivo(true); cliente.setTipoUsuario(0);
        ClienteDetalhesDto detalhes = new ClienteDetalhesDto(cliente);
        assertEquals(7, detalhes.getUserId()); assertEquals("Ana", detalhes.getNome());
        assertEquals("ana@email.com", detalhes.getUsername()); assertEquals("hash", detalhes.getPassword());
        assertTrue(detalhes.isEnabled()); assertEquals("ROLE_CLIENTE", detalhes.getAuthorities().iterator().next().getAuthority());
        assertTrue(detalhes.isAccountNonExpired()); assertTrue(detalhes.isAccountNonLocked());
        assertTrue(detalhes.isCredentialsNonExpired());

        cliente.setTipoUsuario(1);
        assertEquals("ROLE_FUNCIONARIO", new ClienteDetalhesDto(cliente).getAuthorities().iterator().next().getAuthority());
        cliente.setTipoUsuario(2);
        assertEquals("ROLE_ADMIN", new ClienteDetalhesDto(cliente).getAuthorities().iterator().next().getAuthority());
        cliente.setAtivo(false);
        assertFalse(new ClienteDetalhesDto(cliente).isEnabled());
    }
}
