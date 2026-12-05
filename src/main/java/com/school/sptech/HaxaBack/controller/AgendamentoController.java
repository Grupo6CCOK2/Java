package com.school.sptech.HaxaBack.controller;

import com.school.sptech.HaxaBack.dto.AgendamentoRequestDto;
import com.school.sptech.HaxaBack.dto.AgendamentoResponseDto;
import com.school.sptech.HaxaBack.dto.AgendamentoStatusRequestDto;
import com.school.sptech.HaxaBack.entity.Agendamento;
import com.school.sptech.HaxaBack.mapper.AgendamentoMapper;
import com.school.sptech.HaxaBack.service.AgendamentoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.school.sptech.HaxaBack.dto.ClienteDetalhesDto;

@RestController
@RequestMapping("/agendamentos")
@Tag(name = "Agendamentos",description = "Gerenciamento de agendamentos dos clientes")
public class AgendamentoController {

    private final AgendamentoService agendamentoService;

    public AgendamentoController(AgendamentoService agendamentoService) {
        this.agendamentoService = agendamentoService;
    }

    @Operation(summary = "Busca os agendamentos", description = "Busca todos os agendamentos no sistema")
    @GetMapping
    @SecurityRequirement(name = "Bearer")
    public ResponseEntity<List<AgendamentoResponseDto>> buscar(){
        List<Agendamento> agendamentos = agendamentoService.buscar();

        return ResponseEntity.status(200).body(AgendamentoMapper.toResponse(agendamentos));
    }

    @Operation(summary = "Busca um agendamento", description = "Busca um agendamento no sistema")
    @GetMapping("/{id}")
    @SecurityRequirement(name = "Bearer")
    public ResponseEntity<AgendamentoResponseDto> buscarPorId(@PathVariable Integer id) {
        Agendamento agendamento = agendamentoService.buscarPorId(id);

        return ResponseEntity.status(200).body(AgendamentoMapper.toResponse(agendamento));
    }

    @Operation(summary = "Cadastrar agendamento", description = "Realiza o cadastro de um novo agendamento no sistema")
    @PostMapping
    @SecurityRequirement(name = "Bearer")
    public ResponseEntity<AgendamentoResponseDto> cadastrar(@Valid @RequestBody AgendamentoRequestDto dto,
                                                             @AuthenticationPrincipal ClienteDetalhesDto usuario){
        if (usuario.getAuthorities().stream().anyMatch(autoridade -> autoridade.getAuthority().equals("ROLE_CLIENTE"))) {
            dto.setFkUsuario(usuario.getUserId());
        }
        Agendamento agendamento = agendamentoService.cadastrar(
                AgendamentoMapper.toEntity(dto),
                dto.getFkUsuario(),
                dto.getFkFuncionario(),
                dto.getFkDependente(),
                dto.getServicosIds()
        );

        return ResponseEntity.status(201).body(AgendamentoMapper.toResponse(agendamento));
    }

    @Operation(summary = "Atualiza um agendamento", description = "Atualiza um agendamento do sistema")
    @PutMapping("/{id}")
    @SecurityRequirement(name = "Bearer")
    public ResponseEntity<AgendamentoResponseDto> atualizar(@PathVariable Integer id, @Valid @RequestBody AgendamentoRequestDto dto){
        Agendamento agendamento = agendamentoService.atualizar(
                id,
                AgendamentoMapper.toEntity(dto),
                dto.getFkUsuario(),
                dto.getFkFuncionario(),
                dto.getFkDependente(),
                dto.getServicosIds()
        );

        return ResponseEntity.status(200).body(AgendamentoMapper.toResponse(agendamento));
    }

    @Operation(summary = "Atualiza o status do agendamento", description = "Realiza uma transição válida de status")
    @PatchMapping("/{id}/status")
    @SecurityRequirement(name = "Bearer")
    public ResponseEntity<AgendamentoResponseDto> atualizarStatus(
            @PathVariable Integer id, @Valid @RequestBody AgendamentoStatusRequestDto dto) {
        Agendamento atualizado = agendamentoService.atualizarStatus(id, dto.getStatus());
        return ResponseEntity.ok(AgendamentoMapper.toResponse(atualizado));
    }

    @Operation(summary = "Deletar um agendamento", description = "Deletar um agendamento do sistema")
    @DeleteMapping("/{id}")
    @SecurityRequirement(name = "Bearer")
    public ResponseEntity<Void> deletar(@PathVariable Integer id){
        agendamentoService.deletar(id);

        return ResponseEntity.status(204).build();
    }
}
