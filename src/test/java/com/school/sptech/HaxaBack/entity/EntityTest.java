package com.school.sptech.HaxaBack.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

class EntityTest {

    @Test
    void idsCompostosDeDependenteDevemCompararOsDoisCampos() {
        Dependente.DependenteId id = new Dependente.DependenteId(1, 2);
        Dependente.DependenteId igual = new Dependente.DependenteId(1, 2);
        Dependente.DependenteId diferente = new Dependente.DependenteId(1, 3);
        assertEquals(id, igual);
        assertEquals(id.hashCode(), igual.hashCode());
        assertNotEquals(id, diferente);
        assertNotEquals(id, null);
        assertNotEquals(id, "id");
        assertEquals(id, id);
        assertNotEquals(new Dependente.DependenteId(), new Dependente.DependenteId(1, 2));
        id.setIdDependentes(3);
        id.setUsuarioId(4);
        assertEquals(3, id.getIdDependentes());
        assertEquals(4, id.getUsuarioId());
    }

    @Test
    void idsCompostosDeItemServicoDevemCompararOsDoisCampos() {
        ItemServico.ItemServicoId id = new ItemServico.ItemServicoId(1, 2);
        ItemServico.ItemServicoId igual = new ItemServico.ItemServicoId(1, 2);
        assertEquals(id, igual);
        assertEquals(id.hashCode(), igual.hashCode());
        assertNotEquals(id, new ItemServico.ItemServicoId(1, 3));
        assertNotEquals(id, null);
        assertNotEquals(id, "id");
        assertEquals(id, id);
        id.setAgendamentoId(3);
        id.setServicoId(4);
        assertEquals(3, id.getAgendamentoId());
        assertEquals(4, id.getServicoId());
    }

    @Test
    void idsCompostosDeServicoFuncDevemCompararOsDoisCampos() {
        ServicoFunc.ServicoFuncId id = new ServicoFunc.ServicoFuncId(1, 2);
        ServicoFunc.ServicoFuncId igual = new ServicoFunc.ServicoFuncId(1, 2);
        assertEquals(id, igual);
        assertEquals(id.hashCode(), igual.hashCode());
        assertNotEquals(id, new ServicoFunc.ServicoFuncId(1, 3));
        assertNotEquals(id, null);
        assertNotEquals(id, "id");
        assertEquals(id, id);
        id.setFuncionarioId(3);
        id.setServicoId(4);
        assertEquals(3, id.getFuncionarioId());
        assertEquals(4, id.getServicoId());
    }

    @Test
    void entidadesDevemManterRelacionamentosEValores() {
        Cliente cliente = new Cliente();
        cliente.setId(7);
        Dependente dependente = new Dependente();
        dependente.setUsuario(cliente);
        assertEquals(7, dependente.getUsuarioId());
        dependente.setUsuario(null);
        assertNull(dependente.getUsuarioId());

        Funcionario funcionario = new Funcionario(2, cliente);
        Servico servico = new Servico();
        servico.setIdServico(5);
        ServicoFunc servicoFunc = new ServicoFunc(funcionario, servico, LocalTime.of(0, 30));
        assertEquals(2, servicoFunc.getFuncionarioId());
        assertEquals(5, servicoFunc.getServicoId());
        servicoFunc.setFuncionario(null);
        servicoFunc.setServico(null);
        assertNull(servicoFunc.getFuncionarioId());
        assertNull(servicoFunc.getServicoId());

        Agendamento agendamento = new Agendamento();
        ItemServico item = new ItemServico(agendamento, servico, new BigDecimal("12.50"));
        assertEquals(new BigDecimal("12.50"), item.getPrecoUnitario());
        item.setAgendamento(agendamento);
        item.setServico(servico);
        item.setPrecoUnitario(new BigDecimal("15.00"));
        assertEquals(new BigDecimal("15.00"), item.getPrecoUnitario());
    }

    @Test
    void sessaoDeveGuardarUsuarioJtiEEstado() {
        Cliente cliente = new Cliente();
        Sessao sessao = new Sessao(cliente, "token-id");
        assertSame(cliente, sessao.getUsuario());
        assertEquals("token-id", sessao.getJti());
        assertTrue(sessao.getAtiva());
        sessao.setId(4);
        sessao.setAtiva(false);
        assertEquals(4, sessao.getId());
        assertFalse(sessao.getAtiva());
    }
}
