package com.school.sptech.HaxaBack.service;

import com.school.sptech.HaxaBack.dto.FuncionarioRequestDto;
import com.school.sptech.HaxaBack.entity.Cliente;
import com.school.sptech.HaxaBack.entity.Funcionario;
import com.school.sptech.HaxaBack.exception.ObjetoDuplicadoException;
import com.school.sptech.HaxaBack.exception.ObjetoNaoEncontradoException;
import com.school.sptech.HaxaBack.repository.ClienteRepository;
import com.school.sptech.HaxaBack.repository.FuncionarioRepository;
import com.school.sptech.HaxaBack.service.SessaoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FuncionarioServiceTest {

    @Mock
    private FuncionarioRepository funcionarioRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private SessaoService sessaoService;

    @InjectMocks
    private FuncionarioService funcionarioService;

    @Test
    void listarDeveRetornarFuncionarios() {
        List<Funcionario> funcionarios = new ArrayList<>();
        funcionarios.add(new Funcionario());
        funcionarios.add(new Funcionario());

        when(funcionarioRepository.findAll()).thenReturn(funcionarios);

        List<Funcionario> resultado = funcionarioService.listar();

        if (resultado.size() == 2) {
            assertEquals(2, resultado.size());
        } else {
            fail("A lista deveria conter dois funcionários");
        }

        verify(funcionarioRepository, times(1)).findAll();
    }

    @Test
    void listarDeveRetornarListaVazia() {
        when(funcionarioRepository.findAll()).thenReturn(new ArrayList<>());

        List<Funcionario> resultado = funcionarioService.listar();

        if (resultado.isEmpty()) {
            assertTrue(resultado.isEmpty());
        } else {
            fail("A lista deveria estar vazia");
        }

        verify(funcionarioRepository, times(1)).findAll();
    }

    @Test
    void buscarPorIdDeveRetornarFuncionario() {
        Funcionario funcionario = new Funcionario();

        when(funcionarioRepository.findById(1)).thenReturn(Optional.of(funcionario));

        Funcionario resultado = funcionarioService.buscarPorId(1);

        if (resultado != null) {
            assertEquals(funcionario, resultado);
        } else {
            fail("O funcionário deveria ter sido encontrado");
        }

        verify(funcionarioRepository, times(1)).findById(1);
    }

    @Test
    void buscarPorIdDeveLancarExcecaoQuandoFuncionarioNaoExistir() {
        when(funcionarioRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(
                ObjetoNaoEncontradoException.class,
                () -> funcionarioService.buscarPorId(1)
        );

        verify(funcionarioRepository, times(1)).findById(1);
    }

    @Test
    void cadastrarDeveSalvarFuncionarioComAtivoTrueQuandoAtivoForNulo() {
        FuncionarioRequestDto dto = new FuncionarioRequestDto();
        dto.setEmail("funcionario@email.com");
        dto.setSenha("123456");
        dto.setAtivo(null);

        when(clienteRepository.existsByEmail(dto.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(dto.getSenha())).thenReturn("senhaCriptografada");

        when(clienteRepository.save(any(Cliente.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(funcionarioRepository.save(any(Funcionario.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Funcionario resultado = funcionarioService.cadastrar(dto);

        assertNotNull(resultado);
        assertNotNull(resultado.getUsuario());
        assertTrue(resultado.getUsuario().getAtivo());
        assertEquals("senhaCriptografada", resultado.getUsuario().getSenha());

        verify(clienteRepository).save(any(Cliente.class));
        verify(funcionarioRepository).save(any(Funcionario.class));
    }

    @Test
    void cadastrarDeveSalvarFuncionarioComAtivoInformado() {
        FuncionarioRequestDto dto = new FuncionarioRequestDto();
        dto.setEmail("funcionario@email.com");
        dto.setSenha("123456");
        dto.setAtivo(false);

        when(clienteRepository.existsByEmail(dto.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(dto.getSenha())).thenReturn("senhaCriptografada");
        when(clienteRepository.save(any(Cliente.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(funcionarioRepository.save(any(Funcionario.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Funcionario resultado = funcionarioService.cadastrar(dto);

        assertNotNull(resultado);
        assertFalse(resultado.getUsuario().getAtivo());
        assertEquals("senhaCriptografada", resultado.getUsuario().getSenha());

        verify(clienteRepository, times(1)).save(any(Cliente.class));
        verify(funcionarioRepository, times(1)).save(any(Funcionario.class));
    }

    @Test
    void cadastrarDeveLancarExcecaoQuandoEmailJaEstiverCadastrado() {
        FuncionarioRequestDto dto = new FuncionarioRequestDto();
        dto.setEmail("funcionario@email.com");
        dto.setSenha("123456");

        when(clienteRepository.existsByEmail(dto.getEmail())).thenReturn(true);

        assertThrows(
                ObjetoDuplicadoException.class,
                () -> funcionarioService.cadastrar(dto)
        );

        verify(clienteRepository, times(1)).existsByEmail(dto.getEmail());
        verify(clienteRepository, never()).save(any(Cliente.class));
        verify(funcionarioRepository, never()).save(any(Funcionario.class));
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void atualizarDeveAlterarDadosDoFuncionario() {
        Cliente cliente = new Cliente();
        cliente.setId(1);
        cliente.setAtivo(true);

        Funcionario funcionario = new Funcionario();
        funcionario.setUsuario(cliente);

        FuncionarioRequestDto dto = new FuncionarioRequestDto();
        dto.setNome("Novo Nome");
        dto.setSobrenome("Novo Sobrenome");
        dto.setTelefone("11999999999");
        dto.setEmail("novo@email.com");
        dto.setSenha("123456");
        dto.setAtivo(false);

        when(funcionarioRepository.findById(1)).thenReturn(Optional.of(funcionario));
        when(clienteRepository.existsByEmailAndIdNot(dto.getEmail(), 1)).thenReturn(false);
        when(passwordEncoder.encode(dto.getSenha())).thenReturn("senhaCriptografada");
        when(clienteRepository.save(any(Cliente.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Funcionario resultado = funcionarioService.atualizar(1, dto);

        assertNotNull(resultado);
        assertEquals("Novo Nome", cliente.getNome());
        assertEquals("Novo Sobrenome", cliente.getSobrenome());
        assertEquals("11999999999", cliente.getTelefone());
        assertEquals("novo@email.com", cliente.getEmail());
        assertEquals("senhaCriptografada", cliente.getSenha());
        assertFalse(cliente.getAtivo());
        assertEquals(1, cliente.getTipoUsuario());

        verify(funcionarioRepository, times(1)).findById(1);
        verify(clienteRepository, times(1)).existsByEmailAndIdNot(dto.getEmail(), 1);
        verify(clienteRepository, times(1)).save(cliente);
    }

    @Test
    void atualizarDeveManterAtivoQuandoDtoForNulo() {
        Cliente cliente = new Cliente();
        cliente.setId(1);
        cliente.setAtivo(true);

        Funcionario funcionario = new Funcionario();
        funcionario.setUsuario(cliente);

        FuncionarioRequestDto dto = new FuncionarioRequestDto();
        dto.setEmail("funcionario@email.com");
        dto.setSenha("123456");
        dto.setAtivo(null);

        when(funcionarioRepository.findById(1)).thenReturn(Optional.of(funcionario));
        when(clienteRepository.existsByEmailAndIdNot(dto.getEmail(), 1)).thenReturn(false);
        when(passwordEncoder.encode(dto.getSenha())).thenReturn("senhaCriptografada");

        Funcionario resultado = funcionarioService.atualizar(1, dto);

        assertNotNull(resultado);
        assertTrue(cliente.getAtivo());

        verify(clienteRepository, times(1)).save(cliente);
    }

    @Test
    void atualizarDeveLancarExcecaoQuandoFuncionarioNaoExistir() {
        FuncionarioRequestDto dto = new FuncionarioRequestDto();

        when(funcionarioRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(
                ObjetoNaoEncontradoException.class,
                () -> funcionarioService.atualizar(1, dto)
        );

        verify(clienteRepository, never()).existsByEmailAndIdNot(any(), any());
        verify(clienteRepository, never()).save(any(Cliente.class));
    }

    @Test
    void atualizarDeveLancarExcecaoQuandoEmailJaEstiverEmUso() {
        Cliente cliente = new Cliente();
        cliente.setId(1);

        Funcionario funcionario = new Funcionario();
        funcionario.setUsuario(cliente);

        FuncionarioRequestDto dto = new FuncionarioRequestDto();
        dto.setEmail("outro@email.com");

        when(funcionarioRepository.findById(1)).thenReturn(Optional.of(funcionario));
        when(clienteRepository.existsByEmailAndIdNot(dto.getEmail(), 1)).thenReturn(true);

        assertThrows(
                ObjetoDuplicadoException.class,
                () -> funcionarioService.atualizar(1, dto)
        );

        verify(clienteRepository, never()).save(any(Cliente.class));
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void deletarDeveInativarFuncionario() {
        Cliente cliente = new Cliente();
        cliente.setAtivo(true);

        Funcionario funcionario = new Funcionario();
        funcionario.setUsuario(cliente);

        when(funcionarioRepository.findById(1)).thenReturn(Optional.of(funcionario));

        funcionarioService.deletar(1);

        assertFalse(cliente.getAtivo());
        assertEquals(1, cliente.getTipoUsuario());

        verify(funcionarioRepository, times(1)).findById(1);
        verify(clienteRepository, times(1)).save(cliente);
    }

    @Test
    void deletarDeveLancarExcecaoQuandoFuncionarioNaoExistir() {
        when(funcionarioRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(
                ObjetoNaoEncontradoException.class,
                () -> funcionarioService.deletar(1)
        );

        verify(clienteRepository, never()).save(any(Cliente.class));
    }
}
