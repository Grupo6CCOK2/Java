package com.school.sptech.HaxaBack.controller;

import com.school.sptech.HaxaBack.dto.DependenteRequestDto;
import com.school.sptech.HaxaBack.dto.DependenteResponseDto;
import com.school.sptech.HaxaBack.entity.Dependente;
import com.school.sptech.HaxaBack.mapper.DependenteMapper;
import com.school.sptech.HaxaBack.service.DependenteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.school.sptech.HaxaBack.dto.ClienteDetalhesDto;

@RestController
@RequestMapping("/dependentes")
@Tag(name = "Dependentes", description = "Gerenciamento de dependentes dos clientes")
public class DependenteController {

    private final DependenteService dependenteService;

    public DependenteController(DependenteService dependenteService) {
        this.dependenteService = dependenteService;
    }

    @Operation(summary = "Listar dependentes por usuário", description = "Lista todos os dependentes cadastrados de um usuário")
    @GetMapping("/usuario/{usuarioId}")
    @SecurityRequirement(name = "Bearer")
    public ResponseEntity<List<DependenteResponseDto>> listarPorUsuario(@PathVariable Integer usuarioId) {
        List<Dependente> dependentes = dependenteService.listarPorUsuario(usuarioId);
        return ResponseEntity.status(200).body(DependenteMapper.toResponse(dependentes));
    }

    @Operation(summary = "Cadastrar dependente", description = "Cadastra um novo dependente vinculado a um usuário")
    @PostMapping
    @SecurityRequirement(name = "Bearer")
    public ResponseEntity<DependenteResponseDto> cadastrar(@Valid @RequestBody DependenteRequestDto dto,
                                                           @AuthenticationPrincipal ClienteDetalhesDto usuario) {
        if (usuario.getAuthorities().stream().anyMatch(autoridade -> autoridade.getAuthority().equals("ROLE_CLIENTE"))) {
            dto.setFkUsuario(usuario.getUserId());
        }
        Dependente salvo = dependenteService.cadastrar(DependenteMapper.toEntity(dto), dto.getFkUsuario());
        return ResponseEntity.status(201).body(DependenteMapper.toResponse(salvo));
    }
}
