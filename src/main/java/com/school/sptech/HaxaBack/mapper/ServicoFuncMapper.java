package com.school.sptech.HaxaBack.mapper;

import com.school.sptech.HaxaBack.dto.FuncionarioResponseDto;
import com.school.sptech.HaxaBack.dto.ServicoFuncRequestDto;
import com.school.sptech.HaxaBack.dto.ServicoFuncResponseDto;
import com.school.sptech.HaxaBack.entity.ServicoFunc;

import java.util.List;

public class ServicoFuncMapper {

    public static ServicoFunc toEntity(ServicoFuncRequestDto dto) {

        if (dto == null){
            return null;
        }

        ServicoFunc servicoFunc = new ServicoFunc();
        servicoFunc.setTempoDuracao(dto.getTempoDuracao());

        return servicoFunc;
    }

    public static ServicoFuncResponseDto toResponse(ServicoFunc dto) {

        if (dto == null) {
            return null;
        }

        ServicoFuncResponseDto responseDto = new ServicoFuncResponseDto();
        responseDto.setTempoDuracao(dto.getTempoDuracao());

        ServicoFuncResponseDto.FuncionarioResponseResumidoDto funcionario = new ServicoFuncResponseDto.FuncionarioResponseResumidoDto();
        funcionario.setNome(dto.getFuncionario().getUsuario().getNome());
        funcionario.setSobrenome(dto.getFuncionario().getUsuario().getSobrenome());

        ServicoFuncResponseDto.ServicoResponseResumidoDto servico = new ServicoFuncResponseDto.ServicoResponseResumidoDto();
        servico.setTipoServico(dto.getServico().getTipoServico());

        responseDto.setFuncionario(funcionario);
        responseDto.setServico(servico);

        return responseDto;
    }

    public static List<ServicoFuncResponseDto> toResponse(List<ServicoFunc> listaDto){
        return listaDto.stream().map(ServicoFuncMapper::toResponse).toList();
    }
}
