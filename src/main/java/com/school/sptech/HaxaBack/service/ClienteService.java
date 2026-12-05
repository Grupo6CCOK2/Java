package com.school.sptech.HaxaBack.service;

import com.school.sptech.HaxaBack.config.GerenciadorTokenJwt;
import com.school.sptech.HaxaBack.dto.ClienteTokenDto;
import com.school.sptech.HaxaBack.entity.Cliente;
import com.school.sptech.HaxaBack.exception.ObjetoDuplicadoException;
import com.school.sptech.HaxaBack.exception.ObjetoNaoEncontradoException;
import com.school.sptech.HaxaBack.mapper.ClienteMapper;
import com.school.sptech.HaxaBack.repository.ClienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ClienteService {
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private GerenciadorTokenJwt gerenciadorTokenJwt;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private SessaoService sessaoService;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    public List<Cliente> buscarClientes(){
        return clienteRepository.findAll();
    }

    public Cliente buscarPorId(Integer id) {
        Optional<Cliente> clienteOptional = clienteRepository.findById(id);
        if (clienteOptional.isEmpty()){
            throw new ObjetoNaoEncontradoException("Cliente não encontrado");
        }
        return clienteOptional.get();
    }

    public Cliente cadastarCliente(Cliente clienteParaCriar) {
        if (clienteRepository.existsByEmail(clienteParaCriar.getEmail())){
            throw new ObjetoDuplicadoException("Cliente duplicado");
        }

        String senhaCriptografada = passwordEncoder.encode(clienteParaCriar.getSenha());
        clienteParaCriar.setSenha(senhaCriptografada);
        clienteParaCriar.setTipoUsuario(0);

        return clienteRepository.save(clienteParaCriar);
    }

    @Transactional
    public ClienteTokenDto autenticar(Cliente cliente) {
        final UsernamePasswordAuthenticationToken credenciais = new UsernamePasswordAuthenticationToken(
                cliente.getEmail(), cliente.getSenha());

        final Authentication authentication = this.authenticationManager.authenticate(credenciais);

        Cliente clienteAutenticado =
                clienteRepository.findByEmail(cliente.getEmail())
                        .orElseThrow(
                                () -> new ResponseStatusException(404, "Email do usuário não cadastrado", null)
                        );

        if (Boolean.FALSE.equals(clienteAutenticado.getAtivo())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Conta desativada");
        }

        SecurityContextHolder.getContext().setAuthentication(authentication);

        String jti = UUID.randomUUID().toString();
        sessaoService.criar(clienteAutenticado, jti);

        final String token = gerenciadorTokenJwt.generateToken(authentication, jti);

        return ClienteMapper.of(clienteAutenticado, token);
    }

    public Cliente atualizarCliente(Integer id, Cliente clienteParaAtualizar){
        Cliente clienteExistente = clienteRepository.findById(id)
                .orElseThrow(() -> new ObjetoNaoEncontradoException("Cliente não encontrado"));

        if (clienteRepository.existsByEmailAndIdNot(clienteParaAtualizar.getEmail(), id)){
            throw new ObjetoDuplicadoException("Cliente duplicado");
        }

        String senhaCriptografada = passwordEncoder.encode(clienteParaAtualizar.getSenha());
        clienteExistente.setNome(clienteParaAtualizar.getNome());
        clienteExistente.setSobrenome(clienteParaAtualizar.getSobrenome());
        clienteExistente.setTelefone(clienteParaAtualizar.getTelefone());
        clienteExistente.setEmail(clienteParaAtualizar.getEmail());
        clienteExistente.setSenha(senhaCriptografada);
        clienteExistente.setDataNascimento(clienteParaAtualizar.getDataNascimento());
        return clienteRepository.save(clienteExistente);
    }

    @Transactional
    public void deletarCliente(Integer id){
        Optional<Cliente> clienteOptional = clienteRepository.findById(id);
        if (clienteOptional.isEmpty()){
            throw new ObjetoNaoEncontradoException("Cliente não encontrado");
        }
        Cliente cliente = clienteOptional.get();
        cliente.setAtivo(false);
        clienteRepository.save(cliente);
        sessaoService.desativarTodas(cliente);
    }
}
