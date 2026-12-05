package com.school.sptech.HaxaBack.service;

import com.school.sptech.HaxaBack.entity.Cliente;
import com.school.sptech.HaxaBack.entity.Dependente;
import com.school.sptech.HaxaBack.exception.ObjetoNaoEncontradoException;
import com.school.sptech.HaxaBack.repository.ClienteRepository;
import com.school.sptech.HaxaBack.repository.DependenteRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DependenteService {

    private final DependenteRepository dependenteRepository;
    private final ClienteRepository clienteRepository;

    public DependenteService(DependenteRepository dependenteRepository,
                             ClienteRepository clienteRepository) {
        this.dependenteRepository = dependenteRepository;
        this.clienteRepository = clienteRepository;
    }

    public List<Dependente> listarPorUsuario(Integer usuarioId) {
        if (!clienteRepository.existsById(usuarioId)) {
            throw new ObjetoNaoEncontradoException("Cliente não encontrado!");
        }
        return dependenteRepository.findByUsuarioId(usuarioId);
    }

    public Dependente cadastrar(Dependente dependente, Integer usuarioId) {
        Cliente usuario = clienteRepository.findById(usuarioId)
                .orElseThrow(() -> new ObjetoNaoEncontradoException("Cliente não encontrado!"));

        dependente.setUsuario(usuario);
        return dependenteRepository.save(dependente);
    }
}
