package com.school.sptech.HaxaBack.repository;

import com.school.sptech.HaxaBack.entity.Funcionario;
import com.school.sptech.HaxaBack.entity.Servico;
import com.school.sptech.HaxaBack.entity.ServicoFunc;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServicoFuncRepository extends JpaRepository<ServicoFunc, ServicoFunc.ServicoFuncId> {

    List<ServicoFunc> findAllByFuncionario(Funcionario funcionario);

    List<ServicoFunc> findAllByServico(Servico servico);
}
