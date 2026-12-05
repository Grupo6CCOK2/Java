package com.school.sptech.HaxaBack.service;

import com.school.sptech.HaxaBack.entity.*;
import com.school.sptech.HaxaBack.exception.ObjetoDuplicadoException;
import com.school.sptech.HaxaBack.exception.ObjetoNaoEncontradoException;
import com.school.sptech.HaxaBack.repository.FuncionarioRepository;
import com.school.sptech.HaxaBack.repository.ServicoFuncRepository;
import com.school.sptech.HaxaBack.repository.ServicoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServicoFuncServiceTest {

    @Mock private ServicoFuncRepository repository;
    @Mock private FuncionarioRepository funcionarioRepository;
    @Mock private ServicoRepository servicoRepository;
    @InjectMocks private ServicoFuncService service;

    @Test
    void deveAssociarServicoAoFuncionario() {
        Funcionario funcionario = new Funcionario(2, new Cliente());
        Servico servico = new Servico();
        servico.setIdServico(3);
        ServicoFunc entrada = new ServicoFunc();
        when(funcionarioRepository.findById(2)).thenReturn(Optional.of(funcionario));
        when(servicoRepository.findById(3)).thenReturn(Optional.of(servico));
        when(repository.existsById(new ServicoFunc.ServicoFuncId(2, 3))).thenReturn(false);
        when(repository.save(entrada)).thenReturn(entrada);

        ServicoFunc resultado = service.associar(entrada, 2, 3);

        assertSame(funcionario, resultado.getFuncionario());
        assertSame(servico, resultado.getServico());
        verify(repository).save(entrada);
    }

    @Test
    void deveRejeitarAssociacaoComFuncionarioOuServicoAusente() {
        when(funcionarioRepository.findById(2)).thenReturn(Optional.empty());
        when(servicoRepository.findById(3)).thenReturn(Optional.of(new Servico()));
        assertThrows(ObjetoNaoEncontradoException.class,
                () -> service.associar(new ServicoFunc(), 2, 3));

        when(funcionarioRepository.findById(2)).thenReturn(Optional.of(new Funcionario()));
        when(servicoRepository.findById(3)).thenReturn(Optional.empty());
        assertThrows(ObjetoNaoEncontradoException.class,
                () -> service.associar(new ServicoFunc(), 2, 3));
        verify(repository, never()).save(any());
    }

    @Test
    void deveRejeitarAssociacaoDuplicada() {
        when(funcionarioRepository.findById(2)).thenReturn(Optional.of(new Funcionario()));
        when(servicoRepository.findById(3)).thenReturn(Optional.of(new Servico()));
        when(repository.existsById(new ServicoFunc.ServicoFuncId(2, 3))).thenReturn(true);
        assertThrows(ObjetoDuplicadoException.class,
                () -> service.associar(new ServicoFunc(), 2, 3));
        verify(repository, never()).save(any());
    }

    @Test
    void deveListarAssociacoesPorFuncionarioEServico() {
        Funcionario funcionario = new Funcionario();
        Servico servico = new Servico();
        when(funcionarioRepository.findById(2)).thenReturn(Optional.of(funcionario));
        when(servicoRepository.findById(3)).thenReturn(Optional.of(servico));
        when(repository.findAllByFuncionario(funcionario)).thenReturn(List.of(new ServicoFunc()));
        when(repository.findAllByServico(servico)).thenReturn(List.of(new ServicoFunc()));

        assertEquals(1, service.listarPorFuncionario(2).size());
        assertEquals(1, service.listarPorServico(3).size());
    }

    @Test
    void deveRejeitarListagemQuandoFuncionarioOuServicoNaoExistirem() {
        when(funcionarioRepository.findById(2)).thenReturn(Optional.empty());
        when(servicoRepository.findById(3)).thenReturn(Optional.empty());
        assertThrows(ObjetoNaoEncontradoException.class, () -> service.listarPorFuncionario(2));
        assertThrows(ObjetoNaoEncontradoException.class, () -> service.listarPorServico(3));
    }

    @Test
    void deveAtualizarDuracaoEDeletarAssociacaoExistente() {
        ServicoFunc existente = new ServicoFunc();
        when(repository.findById(new ServicoFunc.ServicoFuncId(2, 3))).thenReturn(Optional.of(existente));
        when(repository.existsById(new ServicoFunc.ServicoFuncId(2, 3))).thenReturn(true);
        when(repository.save(existente)).thenReturn(existente);

        assertSame(existente, service.atualizar(2, 3, new ServicoFunc(null, null, LocalTime.of(0, 45))));
        assertEquals(LocalTime.of(0, 45), existente.getTempoDuracao());
        service.deletar(2, 3);
        verify(repository).deleteById(new ServicoFunc.ServicoFuncId(2, 3));
    }

    @Test
    void deveRejeitarAtualizacaoOuExclusaoSemAssociacao() {
        when(repository.findById(new ServicoFunc.ServicoFuncId(2, 3))).thenReturn(Optional.empty());
        when(repository.existsById(new ServicoFunc.ServicoFuncId(2, 3))).thenReturn(false);
        assertThrows(ObjetoNaoEncontradoException.class,
                () -> service.atualizar(2, 3, new ServicoFunc()));
        assertThrows(ObjetoNaoEncontradoException.class, () -> service.deletar(2, 3));
        verify(repository, never()).deleteById(any());
    }
}
