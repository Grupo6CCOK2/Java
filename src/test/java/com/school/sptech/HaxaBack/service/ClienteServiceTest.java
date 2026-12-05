package com.school.sptech.HaxaBack.service;

import com.school.sptech.HaxaBack.config.GerenciadorTokenJwt;
import com.school.sptech.HaxaBack.dto.ClienteTokenDto;
import com.school.sptech.HaxaBack.entity.Cliente;
import com.school.sptech.HaxaBack.exception.ObjetoDuplicadoException;
import com.school.sptech.HaxaBack.exception.ObjetoNaoEncontradoException;
import com.school.sptech.HaxaBack.repository.ClienteRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private GerenciadorTokenJwt gerenciadorTokenJwt;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private SessaoService sessaoService;

    private ClienteService clienteService;

    @BeforeEach
    void configurar() {
        clienteService = new ClienteService(clienteRepository);

        ReflectionTestUtils.setField(clienteService, "passwordEncoder", passwordEncoder);
        ReflectionTestUtils.setField(clienteService, "gerenciadorTokenJwt", gerenciadorTokenJwt);
        ReflectionTestUtils.setField(clienteService, "authenticationManager", authenticationManager);
        ReflectionTestUtils.setField(clienteService, "sessaoService", sessaoService);
    }

    @Test
    void deveBuscarTodosOsClientes() {
        List<Cliente> clientes = new ArrayList<>();
        clientes.add(new Cliente());

        when(clienteRepository.findAll()).thenReturn(clientes);

        List<Cliente> resultado = clienteService.buscarClientes();

        if (!resultado.isEmpty()) {
            assertEquals(1, resultado.size());
        } else {
            fail("Deveria retornar clientes");
        }
    }

    @Test
    void deveRetornarListaVaziaDeClientes() {
        when(clienteRepository.findAll()).thenReturn(new ArrayList<>());

        List<Cliente> resultado = clienteService.buscarClientes();

        if (resultado.isEmpty()) {
            assertTrue(resultado.isEmpty());
        } else {
            fail("A lista deveria estar vazia");
        }
    }

    @Test
    void deveBuscarClientePorId() {
        Cliente cliente = new Cliente();

        when(clienteRepository.findById(1)).thenReturn(Optional.of(cliente));

        Cliente resultado = clienteService.buscarPorId(1);

        assertEquals(cliente, resultado);
    }

    @Test
    void deveLancarExcecaoQuandoClienteNaoForEncontrado() {
        when(clienteRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(ObjetoNaoEncontradoException.class,
                () -> clienteService.buscarPorId(1));
    }

    @Test
    void deveCadastrarCliente() {
        Cliente cliente = new Cliente();
        cliente.setEmail("teste@email.com");
        cliente.setSenha("123456");
        cliente.setTipoUsuario(2);

        when(clienteRepository.existsByEmail("teste@email.com")).thenReturn(false);
        when(passwordEncoder.encode("123456")).thenReturn("senhaCriptografada");
        when(clienteRepository.save(cliente)).thenReturn(cliente);

        Cliente resultado = clienteService.cadastarCliente(cliente);

        assertNotNull(resultado);
        assertEquals("senhaCriptografada", resultado.getSenha());
        assertEquals(0, resultado.getTipoUsuario());

        verify(passwordEncoder).encode("123456");
        verify(clienteRepository).save(cliente);
    }

    @Test
    void deveLancarExcecaoQuandoEmailJaEstiverCadastrado() {
        Cliente cliente = new Cliente();
        cliente.setEmail("teste@email.com");
        cliente.setSenha("123456");

        when(clienteRepository.existsByEmail("teste@email.com")).thenReturn(true);

        assertThrows(ObjetoDuplicadoException.class,
                () -> clienteService.cadastarCliente(cliente));

        verify(passwordEncoder, never()).encode(anyString());
        verify(clienteRepository, never()).save(any());
    }

    @Test
    void deveAtualizarCliente() {
        Cliente cliente = new Cliente();
        cliente.setEmail("novo@email.com");
        cliente.setSenha("123456");

        Cliente clienteExistente = new Cliente();
        clienteExistente.setId(1);
        clienteExistente.setTipoUsuario(1);
        clienteExistente.setAtivo(true);
        when(clienteRepository.findById(1)).thenReturn(Optional.of(clienteExistente));
        when(clienteRepository.existsByEmailAndIdNot("novo@email.com", 1))
                .thenReturn(false);
        when(passwordEncoder.encode("123456")).thenReturn("senhaCriptografada");
        when(clienteRepository.save(clienteExistente)).thenReturn(clienteExistente);

        Cliente resultado = clienteService.atualizarCliente(1, cliente);

        assertNotNull(resultado);
        assertEquals(1, resultado.getId());
        assertEquals("senhaCriptografada", resultado.getSenha());
        assertEquals(1, resultado.getTipoUsuario());
        assertTrue(resultado.getAtivo());

        verify(clienteRepository).save(clienteExistente);
    }

    @Test
    void deveLancarExcecaoQuandoClienteNaoExistirNaAtualizacao() {
        Cliente cliente = new Cliente();
        cliente.setEmail("teste@email.com");
        cliente.setSenha("123456");

        when(clienteRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(ObjetoNaoEncontradoException.class,
                () -> clienteService.atualizarCliente(1, cliente));

        verify(passwordEncoder, never()).encode(anyString());
        verify(clienteRepository, never()).save(any());
    }

    @Test
    void deveLancarExcecaoQuandoEmailJaEstiverEmUsoNaAtualizacao() {
        Cliente cliente = new Cliente();
        cliente.setEmail("teste@email.com");
        cliente.setSenha("123456");

        when(clienteRepository.findById(1)).thenReturn(Optional.of(new Cliente()));
        when(clienteRepository.existsByEmailAndIdNot("teste@email.com", 1))
                .thenReturn(true);

        assertThrows(ObjetoDuplicadoException.class,
                () -> clienteService.atualizarCliente(1, cliente));

        verify(passwordEncoder, never()).encode(anyString());
        verify(clienteRepository, never()).save(any());
    }

    @Test
    void deveDeletarClienteDesativandoSuaConta() {
        Cliente cliente = new Cliente();

        when(clienteRepository.findById(1)).thenReturn(Optional.of(cliente));
        when(clienteRepository.save(cliente)).thenReturn(cliente);

        clienteService.deletarCliente(1);

        assertFalse(cliente.getAtivo());
        verify(clienteRepository).save(cliente);
    }

    @Test
    void deveLancarExcecaoQuandoClienteNaoExistirNaExclusao() {
        when(clienteRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(ObjetoNaoEncontradoException.class,
                () -> clienteService.deletarCliente(1));

        verify(clienteRepository, never()).save(any());
    }

    @Test
    void deveAutenticarCliente() {
        Cliente cliente = new Cliente();
        cliente.setEmail("teste@email.com");
        cliente.setSenha("123456");

        Authentication authentication = mock(Authentication.class);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(clienteRepository.findByEmail("teste@email.com"))
                .thenReturn(Optional.of(cliente));
        when(gerenciadorTokenJwt.generateToken(any(Authentication.class), anyString()))
                .thenReturn("tokenTeste");

        ClienteTokenDto resultado = clienteService.autenticar(cliente);

        assertNotNull(resultado);

        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(sessaoService).criar(eq(cliente), anyString());
        verify(gerenciadorTokenJwt).generateToken(eq(authentication), anyString());

        SecurityContextHolder.clearContext();
    }

    @Test
    void deveLancarExcecaoQuandoEmailNaoEstiverCadastradoNaAutenticacao() {
        Cliente cliente = new Cliente();
        cliente.setEmail("teste@email.com");
        cliente.setSenha("123456");

        Authentication authentication = mock(Authentication.class);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(clienteRepository.findByEmail("teste@email.com"))
                .thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class,
                () -> clienteService.autenticar(cliente));

        verify(sessaoService, never()).criar(any(), anyString());
        verify(gerenciadorTokenJwt, never()).generateToken(any(), anyString());

        SecurityContextHolder.clearContext();
    }

    @Test
    void deveLancarExcecaoQuandoContaEstiverDesativadaNaAutenticacao() {
        Cliente cliente = new Cliente();
        cliente.setEmail("teste@email.com");
        cliente.setSenha("123456");

        Cliente clienteBanco = new Cliente();
        clienteBanco.setEmail("teste@email.com");
        clienteBanco.setAtivo(false);

        Authentication authentication = mock(Authentication.class);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(clienteRepository.findByEmail("teste@email.com"))
                .thenReturn(Optional.of(clienteBanco));

        ResponseStatusException excecao = assertThrows(ResponseStatusException.class,
                () -> clienteService.autenticar(cliente));

        assertEquals(400, excecao.getStatusCode().value());
        verify(sessaoService, never()).criar(any(), anyString());
        verify(gerenciadorTokenJwt, never()).generateToken(any(), anyString());

        SecurityContextHolder.clearContext();
    }
}
