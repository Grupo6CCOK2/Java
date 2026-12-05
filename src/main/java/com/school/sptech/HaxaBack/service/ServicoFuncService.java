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

        ServicoFunc.ServicoFuncId id = new ServicoFunc.ServicoFuncId(funcionarioId, servicoId);
        if (repository.existsById(id)){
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

        return repository.findAllByFuncionario(funcionarioOptional.get());
    }

    public List<ServicoFunc> listarPorServico(Integer idServico){
        Optional<Servico> servicoOptional = servicoRepository.findById(idServico);

        if (servicoOptional.isEmpty()){
            throw new ObjetoNaoEncontradoException("Serviço não encontrado.");
        }

        return repository.findAllByServico(servicoOptional.get());
    }

    public ServicoFunc atualizar(Integer funcionarioId, Integer servicoId, ServicoFunc servicoFunc) {
        ServicoFunc.ServicoFuncId id = new ServicoFunc.ServicoFuncId(funcionarioId, servicoId);
        ServicoFunc existente = repository.findById(id)
                .orElseThrow(() -> new ObjetoNaoEncontradoException("Objeto não encontrado"));

        existente.setTempoDuracao(servicoFunc.getTempoDuracao());

        return repository.save(existente);
    }

    public void deletar(Integer funcionarioId, Integer servicoId){
        ServicoFunc.ServicoFuncId id = new ServicoFunc.ServicoFuncId(funcionarioId, servicoId);
        if (!repository.existsById(id)){
            throw new ObjetoNaoEncontradoException("Objeto não encontrado");
        }

        repository.deleteById(id);
    }
}
