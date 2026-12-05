package com.school.sptech.HaxaBack.service;

import com.school.sptech.HaxaBack.config.AutenticacaoProvider;
import com.school.sptech.HaxaBack.entity.Cliente;
import com.school.sptech.HaxaBack.entity.Sessao;
import com.school.sptech.HaxaBack.exception.ObjetoNaoEncontradoException;
import com.school.sptech.HaxaBack.repository.ClienteRepository;
import com.school.sptech.HaxaBack.repository.SessaoRepository;
import com.school.sptech.HaxaBack.validator.SenhaForteValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SessaoAutenticacaoServiceTest {

    @Mock private ClienteRepository clienteRepository;
    @Mock private SessaoRepository sessaoRepository;
    @InjectMocks private AutenticacaoService autenticacaoService;
    @InjectMocks private SessaoService sessaoService;

    @Test
    void deveCarregarUsuarioPorEmail() {
        Cliente cliente = new Cliente();
        cliente.setEmail("ana@email.com");
        cliente.setSenha("hash");
        cliente.setAtivo(true);
        when(clienteRepository.findByEmail("ana@email.com")).thenReturn(Optional.of(cliente));

        assertEquals("ana@email.com", autenticacaoService.loadUserByUsername("ana@email.com").getUsername());
        assertThrows(UsernameNotFoundException.class,
                () -> autenticacaoService.loadUserByUsername("ausente@email.com"));
    }

    @Test
    void deveCriarEConsultarSessaoAtiva() {
        Cliente cliente = new Cliente();
        when(sessaoRepository.save(any(Sessao.class))).thenAnswer(invocation -> invocation.getArgument(0));
        Sessao criada = sessaoService.criar(cliente, "jti-1");
        assertSame(cliente, criada.getUsuario());
        assertEquals("jti-1", criada.getJti());
        assertTrue(criada.getAtiva());

        when(sessaoRepository.findByJtiAndUsuario_EmailAndAtivaTrue("jti-1", "ana@email.com"))
                .thenReturn(Optional.of(criada));
        assertTrue(sessaoService.sessaoEstaAtiva("jti-1", "ana@email.com"));
        assertFalse(sessaoService.sessaoEstaAtiva(" ", "ana@email.com"));
        assertFalse(sessaoService.sessaoEstaAtiva("jti-1", null));
        when(sessaoRepository.findByJtiAndUsuario_EmailAndAtivaTrue("jti-2", "ana@email.com"))
                .thenReturn(Optional.empty());
        assertFalse(sessaoService.sessaoEstaAtiva("jti-2", "ana@email.com"));
    }

    @Test
    void deveDesativarUmaOuTodasAsSessoes() {
        Sessao sessao = new Sessao(new Cliente(), "jti-1");
        when(sessaoRepository.findByJti("jti-1")).thenReturn(Optional.of(sessao));
        sessaoService.desativar("jti-1");
        assertFalse(sessao.getAtiva());
        verify(sessaoRepository).save(sessao);

        sessao.setAtiva(true);
        when(sessaoRepository.findAllByUsuarioAndAtivaTrue(sessao.getUsuario())).thenReturn(List.of(sessao));
        sessaoService.desativarTodas(sessao.getUsuario());
        assertFalse(sessao.getAtiva());
        verify(sessaoRepository).saveAll(List.of(sessao));

        sessaoService.desativar(" ");
        when(sessaoRepository.findByJti("inexistente")).thenReturn(Optional.empty());
        sessaoService.desativar("inexistente");
        verify(sessaoRepository, never()).saveAll(List.of());
    }

    @Test
    void providerDeveAceitarCredencialValidaERetornarAuthorities() {
        Cliente cliente = new Cliente();
        cliente.setEmail("ana@email.com");
        cliente.setSenha("hash");
        cliente.setAtivo(true);
        cliente.setTipoUsuario(0);
        when(clienteRepository.findByEmail("ana@email.com")).thenReturn(Optional.of(cliente));
        PasswordEncoder encoder = mock(PasswordEncoder.class);
        when(encoder.matches("Senha123", "hash")).thenReturn(true);
        AutenticacaoProvider provider = new AutenticacaoProvider(autenticacaoService, encoder);

        var token = new UsernamePasswordAuthenticationToken("ana@email.com", "Senha123");
        var resultado = provider.authenticate(token);
        assertTrue(resultado.isAuthenticated());
        assertEquals("ROLE_CLIENTE", resultado.getAuthorities().iterator().next().getAuthority());
        assertTrue(provider.supports(UsernamePasswordAuthenticationToken.class));
        assertFalse(provider.supports(String.class));

        when(encoder.matches("errada", "hash")).thenReturn(false);
        assertThrows(BadCredentialsException.class, () -> provider.authenticate(
                new UsernamePasswordAuthenticationToken("ana@email.com", "errada")));

        cliente.setAtivo(false);
        assertThrows(DisabledException.class, () -> provider.authenticate(token));
    }

    @Test
    void validadorDeSenhaDeveAceitarApenasSenhaComSeisCaracteresLetrasENumeros() {
        SenhaForteValidator validator = new SenhaForteValidator();
        assertTrue(validator.isValid(null, null));
        assertTrue(validator.isValid("Senha1", null));
        assertFalse(validator.isValid("Ab1", null));
        assertFalse(validator.isValid("abcdef", null));
        assertFalse(validator.isValid("123456", null));
    }
}
