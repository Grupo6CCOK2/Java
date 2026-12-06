package com.school.sptech.HaxaBack.mapper;

import com.school.sptech.HaxaBack.dto.DependenteRequestDto;
import com.school.sptech.HaxaBack.dto.DependenteResponseDto;
import com.school.sptech.HaxaBack.entity.Dependente;

import java.util.List;

public class DependenteMapper {

    public static Dependente toEntity(DependenteRequestDto dto) {
        if (dto == null) {
            return null;
        }

        Dependente dependente = new Dependente();
        dependente.setNome(dto.getNome());
        dependente.setParentesco(dto.getParentesco());
        dependente.setDataNascimento(dto.getDataNascimento());
        return dependente;
    }

    public static DependenteResponseDto toResponse(Dependente entity) {
        if (entity == null) {
            return null;
        }

        DependenteResponseDto resposta = new DependenteResponseDto(
                entity.getIdDependentes(),
                entity.getNome(),
                entity.getParentesco(),
                entity.getUsuarioId()
        );
        resposta.setDataNascimento(entity.getDataNascimento());
        return resposta;
    }

    public static List<DependenteResponseDto> toResponse(List<Dependente> entities) {
        return entities.stream().map(DependenteMapper::toResponse).toList();
    }
}
