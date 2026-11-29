package com.school.sptech.HaxaBack.service;

import com.school.sptech.HaxaBack.entity.Funcionario;
import com.school.sptech.HaxaBack.entity.Servico;
import com.school.sptech.HaxaBack.entity.ServicoFunc;
import com.school.sptech.HaxaBack.exception.ObjetoDuplicadoException;
import com.school.sptech.HaxaBack.exception.ObjetoNaoEncontradoException;
import com.school.sptech.HaxaBack.repository.FuncionarioRepository;
import com.school.sptech.HaxaBack.repository.ServicoFuncRepository;
import com.school.sptech.HaxaBack.repository.ServicoRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ServicoFuncService {

    private final ServicoFuncRepository repository;
    private final FuncionarioRepository funcionarioRepository;
    private final ServicoRepository servicoRepository;

    public ServicoFuncService(ServicoFuncRepository repository, FuncionarioRepository funcionarioRepository, ServicoRepository servicoRepository) {
        this.repository = repository;
        this.funcionarioRepository = funcionarioRepository;
        this.servicoRepository = servicoRepository;
    }

    public ServicoFunc associar(ServicoFunc servicoFunc, Integer funcionarioId, Integer servicoId) {

        Optional<Funcionario> funcionarioOptional = funcionarioRepository.findById(funcionarioId);
        Optional<Servico> servicoOptional = servicoRepository.findById(servicoId);

        if (funcionarioOptional.isEmpty() || servicoOptional.isEmpty()){
            throw new ObjetoNaoEncontradoException("Objeto não encontrado");
        }

        Funcionario funcionario = funcionarioOptional.get();
        Servico servico = servicoOptional.get();

        if (repository.existsByFuncionarioAndServico(funcionario, servico)){
            throw new ObjetoDuplicadoException("Essa associação já existe.");
        }

        servicoFunc.setFuncionario(funcionario);
        servicoFunc.setServico(servico);

        return repository.save(servicoFunc);
    }

    public List<ServicoFunc> listarPorFuncionario(Integer idFuncionario) {
        Optional<Funcionario> funcionarioOptional = funcionarioRepository.findById(idFuncionario);

        if (funcionarioOptional.isEmpty()){
            throw new ObjetoNaoEncontradoException("Funcionário não encontrado.");
        }

        List<ServicoFunc> servicoFuncList = repository.findAllByFuncionario(funcionarioOptional.get());

        return servicoFuncList;
    }

    public List<ServicoFunc> listarPorServico(Integer idServico){
        Optional<Servico> servicoOptional = servicoRepository.findById(idServico);

        if (servicoOptional.isEmpty()){
            throw new ObjetoNaoEncontradoException("Serviço não encontrado.");
        }

        List<ServicoFunc> servicoFuncList = repository.findAllByServico(servicoOptional.get());

        return servicoFuncList;
    }

    public ServicoFunc atualizar(Long idServicoFunc, ServicoFunc servicoFunc, Integer funcionarioId, Integer servicoId) {
        if (!repository.existsById(idServicoFunc)){
            throw new ObjetoNaoEncontradoException("Objeto não encontrado");
        }

        Optional<Funcionario> funcionarioOptional = funcionarioRepository.findById(funcionarioId);
        Optional<Servico> servicoOptional = servicoRepository.findById(servicoId);

        if (funcionarioOptional.isEmpty() || servicoOptional.isEmpty()){
            throw new ObjetoNaoEncontradoException("Objeto não encontrado");
        }

        Funcionario funcionario = funcionarioOptional.get();
        Servico servico = servicoOptional.get();

        if (repository.existsByFuncionarioAndServicoAndIdNot(funcionario, servico, idServicoFunc)){
            throw new ObjetoDuplicadoException("Essa associação já existe.");
        }

        servicoFunc.setFuncionario(funcionario);
        servicoFunc.setServico(servico);
        servicoFunc.setId(idServicoFunc);

        return repository.save(servicoFunc);
    }

    public void deletar(Long id){
        if (!repository.existsById(id)){
            throw new ObjetoNaoEncontradoException("Objeto não encontrado");
        }

        repository.deleteById(id);
    }
}
