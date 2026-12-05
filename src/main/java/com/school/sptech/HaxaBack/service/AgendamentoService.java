package com.school.sptech.HaxaBack.service;

import com.school.sptech.HaxaBack.entity.Agendamento;
import com.school.sptech.HaxaBack.entity.Cliente;
import com.school.sptech.HaxaBack.entity.Dependente;
import com.school.sptech.HaxaBack.entity.Funcionario;
import com.school.sptech.HaxaBack.entity.ItemServico;
import com.school.sptech.HaxaBack.entity.Servico;
import com.school.sptech.HaxaBack.entity.ServicoFunc;
import com.school.sptech.HaxaBack.entity.StatusAgendamento;
import com.school.sptech.HaxaBack.exception.ObjetoDuplicadoException;
import com.school.sptech.HaxaBack.exception.ObjetoNaoEncontradoException;
import com.school.sptech.HaxaBack.repository.AgendamentoRepository;
import com.school.sptech.HaxaBack.repository.ClienteRepository;
import com.school.sptech.HaxaBack.repository.DependenteRepository;
import com.school.sptech.HaxaBack.repository.FuncionarioRepository;
import com.school.sptech.HaxaBack.repository.ItemServicoRepository;
import com.school.sptech.HaxaBack.repository.ServicoRepository;
import com.school.sptech.HaxaBack.repository.ServicoFuncRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.time.Duration;
import java.time.LocalTime;

@Service
public class AgendamentoService {

    private final AgendamentoRepository agendamentoRepository;
    private final ClienteRepository clienteRepository;
    private final FuncionarioRepository funcionarioRepository;
    private final DependenteRepository dependenteRepository;
    private final ServicoRepository servicoRepository;
    private final ItemServicoRepository itemServicoRepository;
    private final ServicoFuncRepository servicoFuncRepository;
    private final EstrategiaConflitoAgenda estrategiaConflitoAgenda;

    public AgendamentoService(AgendamentoRepository agendamentoRepository,
                              ClienteRepository clienteRepository,
                              FuncionarioRepository funcionarioRepository,
                              DependenteRepository dependenteRepository,
                              ServicoRepository servicoRepository,
                              ItemServicoRepository itemServicoRepository,
                              ServicoFuncRepository servicoFuncRepository,
                              EstrategiaConflitoAgenda estrategiaConflitoAgenda) {
        this.agendamentoRepository = agendamentoRepository;
        this.clienteRepository = clienteRepository;
        this.funcionarioRepository = funcionarioRepository;
        this.dependenteRepository = dependenteRepository;
        this.servicoRepository = servicoRepository;
        this.itemServicoRepository = itemServicoRepository;
        this.servicoFuncRepository = servicoFuncRepository;
        this.estrategiaConflitoAgenda = estrategiaConflitoAgenda;
    }

    public List<Agendamento> buscar(){
        List<Agendamento> agendamentos = agendamentoRepository.findAll();

        return agendamentos;
    }

    public Agendamento buscarPorId(Integer id){
        Optional<Agendamento> agendamentoOptional = agendamentoRepository.findById(id);

        if (agendamentoOptional.isEmpty()){
            throw new ObjetoNaoEncontradoException("Agendamento não encontrado!");
        }

        return agendamentoOptional.get();
    }

    @Transactional
    public Agendamento atualizarStatus(Integer id, StatusAgendamento novoStatus) {
        Agendamento agendamento = buscarPorId(id);
        StatusAgendamento statusAtual = agendamento.getStatus();
        boolean transicaoPermitida = statusAtual == StatusAgendamento.Pendente
                && (novoStatus == StatusAgendamento.Confirmado || novoStatus == StatusAgendamento.Cancelado)
                || statusAtual == StatusAgendamento.Confirmado
                && (novoStatus == StatusAgendamento.Cancelado || novoStatus == StatusAgendamento.Concluido);

        if (!transicaoPermitida) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Transição de status do agendamento não permitida.");
        }

        agendamento.setStatus(novoStatus);
        return agendamentoRepository.save(agendamento);
    }

    @Transactional
    public Agendamento cadastrar(Agendamento agendamento,
                                 Integer clienteId,
                                 Integer funcionarioId,
                                 Integer dependenteId,
                                 List<Integer> servicosIds){
        Optional<Cliente> clienteOptional = clienteRepository.findById(clienteId);

        if (clienteOptional.isEmpty()){
            throw new ObjetoNaoEncontradoException("Cliente não encontrado!");
        }

        Funcionario funcionario = funcionarioRepository.findById(funcionarioId)
                .orElseThrow(() -> new ObjetoNaoEncontradoException("Funcionário não encontrado!"));

        Dependente dependente = buscarDependente(dependenteId, clienteId);
        List<Servico> servicos = buscarServicos(servicosIds);

        validarDisponibilidade(agendamento, funcionario, funcionarioId, servicos, null);

        agendamento.setFkUsuario(clienteOptional.get());
        agendamento.setFuncionario(funcionario);
        agendamento.setDependente(dependente);
        agendamento.setStatus(StatusAgendamento.Pendente);

        Agendamento salvo = agendamentoRepository.save(agendamento);
        salvo.setItensServico(salvarItensServico(salvo, servicos));

        return salvo;
    }

    @Transactional
    public Agendamento atualizar(Integer id,
                                 Agendamento agendamento,
                                 Integer clienteId,
                                 Integer funcionarioId,
                                 Integer dependenteId,
                                 List<Integer> servicosIds){
        Optional<Cliente> clienteOptional = clienteRepository.findById(clienteId);

        if (!agendamentoRepository.existsById(id)){
            throw new ObjetoNaoEncontradoException("Agendamento não encontrado!");
        }

        if (clienteOptional.isEmpty()){
            throw new ObjetoNaoEncontradoException("Cliente não encontrado!");
        }

        Funcionario funcionario = funcionarioRepository.findById(funcionarioId)
                .orElseThrow(() -> new ObjetoNaoEncontradoException("Funcionário não encontrado!"));

        Dependente dependente = buscarDependente(dependenteId, clienteId);
        List<Servico> servicos = buscarServicos(servicosIds);

        validarDisponibilidade(agendamento, funcionario, funcionarioId, servicos, id);

        agendamento.setFkUsuario(clienteOptional.get());
        agendamento.setFuncionario(funcionario);
        agendamento.setDependente(dependente);
        Agendamento existente = buscarPorId(id);
        agendamento.setId(id);
        agendamento.setStatus(existente.getStatus());

        Agendamento salvo = agendamentoRepository.save(agendamento);
        itemServicoRepository.deleteByAgendamentoId(id);
        itemServicoRepository.flush();
        salvo.setItensServico(salvarItensServico(salvo, servicos));

        return salvo;
    }

    @Transactional
    public void deletar(Integer id){
        if (!agendamentoRepository.existsById(id)){
            throw new ObjetoNaoEncontradoException("Agendamento não encontrado!");
        }

        itemServicoRepository.deleteByAgendamentoId(id);
        itemServicoRepository.flush();
        agendamentoRepository.deleteById(id);
    }

    private Dependente buscarDependente(Integer dependenteId, Integer clienteId) {
        if (dependenteId == null) {
            return null;
        }
        return dependenteRepository.findByIdDependentesAndUsuarioId(dependenteId, clienteId)
                .orElseThrow(() -> new ObjetoNaoEncontradoException("Dependente não encontrado!"));
    }

    private List<Servico> buscarServicos(List<Integer> servicosIds) {
        Set<Integer> idsUnicos = new LinkedHashSet<>(servicosIds);
        List<Servico> servicos = new ArrayList<>();
        for (Integer servicoId : idsUnicos) {
            Servico servico = servicoRepository.findById(servicoId)
                    .orElseThrow(() -> new ObjetoNaoEncontradoException("Serviço não encontrado!"));
            if (servico.getIdServico() == null) {
                servico.setIdServico(servicoId);
            }
            servicos.add(servico);
        }
        return servicos;
    }

    private List<ItemServico> salvarItensServico(Agendamento agendamento, List<Servico> servicos) {
        List<ItemServico> itens = new ArrayList<>();
        for (Servico servico : servicos) {
            itens.add(new ItemServico(agendamento, servico, servico.getValor()));
        }
        return itemServicoRepository.saveAll(itens);
    }

    private void validarDisponibilidade(Agendamento agendamento, Funcionario funcionario, Integer funcionarioId,
                                        List<Servico> servicos, Integer ignorarId) {
        if (agendamento.getData() == null || agendamento.getHorario() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Data e horário do agendamento são obrigatórios.");
        }
        if (agendamento.getData().isBefore(java.time.LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A data do agendamento deve ser hoje ou uma data futura.");
        }
        if (agendamento.getData().equals(java.time.LocalDate.now())
                && !agendamento.getHorario().isAfter(LocalTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "O horário do agendamento deve ser futuro.");
        }

        List<ServicoFunc> servicosDoFuncionario = servicoFuncRepository.findAllByFuncionario(funcionario);
        Duration duracao = Duration.ZERO;
        for (Servico servico : servicos) {
            ServicoFunc servicoFunc = servicosDoFuncionario.stream()
                    .filter(item -> item.getServicoId().equals(servico.getIdServico()))
                    .findFirst()
                    .orElseThrow(() -> new ObjetoNaoEncontradoException(
                            "Funcionário não está associado ao serviço " + servico.getIdServico() + "!"));
            if (servicoFunc.getTempoDuracao() == null) {
                throw new IllegalStateException("A duração do serviço para este funcionário não foi configurada.");
            }
            duracao = duracao.plus(Duration.between(LocalTime.MIDNIGHT, servicoFunc.getTempoDuracao()));
        }
        if (duracao.isZero() || duracao.isNegative()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A duração total do agendamento deve ser maior que zero.");
        }

        LocalTime fimNovo = agendamento.getHorario().plus(duracao);
        Duration ateMeiaNoite = Duration.ofSeconds(86400L - agendamento.getHorario().toSecondOfDay())
                .minusNanos(agendamento.getHorario().getNano());
        if (duracao.compareTo(ateMeiaNoite) >= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "O agendamento não pode ultrapassar a meia-noite.");
        }

        boolean mesmoHorario = ignorarId == null
                ? agendamentoRepository.existsByDataAndHorarioAndFuncionarioIdAndStatusNot(
                    agendamento.getData(), agendamento.getHorario(), funcionarioId, StatusAgendamento.Cancelado)
                : agendamentoRepository.existsByDataAndHorarioAndFuncionarioIdAndStatusNotAndIdNot(
                    agendamento.getData(), agendamento.getHorario(), funcionarioId, StatusAgendamento.Cancelado, ignorarId);
        if (mesmoHorario) {
            throw new ObjetoDuplicadoException("Agendamento já existente!");
        }

        List<Agendamento> existentes = agendamentoRepository.findByDataAndFuncionario_IdAndStatusNot(
                agendamento.getData(), funcionarioId, StatusAgendamento.Cancelado);
        for (Agendamento existente : existentes) {
            if (ignorarId != null && ignorarId.equals(existente.getId())) {
                continue;
            }
            Duration duracaoExistente = calcularDuracao(existente, servicosDoFuncionario);
            LocalTime fimExistente = existente.getHorario().plus(duracaoExistente);
            if (estrategiaConflitoAgenda.conflita(agendamento.getHorario(), fimNovo,
                    existente.getHorario(), fimExistente)) {
                throw new ObjetoDuplicadoException("Agendamento conflita com outro horário do funcionário!");
            }
        }
    }

    private Duration calcularDuracao(Agendamento agendamento, List<ServicoFunc> servicosDoFuncionario) {
        Duration duracao = Duration.ZERO;
        List<ItemServico> itens = itemServicoRepository.findByAgendamentoId(agendamento.getId());
        for (ItemServico item : itens) {
            ServicoFunc servicoFunc = servicosDoFuncionario.stream()
                    .filter(servico -> servico.getServicoId().equals(item.getServicoId()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Duração de serviço agendado não encontrada."));
            if (servicoFunc.getTempoDuracao() == null) {
                throw new IllegalStateException("A duração do serviço para este funcionário não foi configurada.");
            }
            duracao = duracao.plus(Duration.between(LocalTime.MIDNIGHT, servicoFunc.getTempoDuracao()));
        }
        if (duracao.isZero() || duracao.isNegative()) {
            throw new IllegalStateException("O agendamento existente não possui uma duração válida.");
        }
        Duration ateMeiaNoite = Duration.ofSeconds(86400L - agendamento.getHorario().toSecondOfDay())
                .minusNanos(agendamento.getHorario().getNano());
        if (duracao.compareTo(ateMeiaNoite) >= 0) {
            throw new IllegalStateException("O agendamento existente ultrapassa a meia-noite.");
        }
        return duracao;
    }
}
