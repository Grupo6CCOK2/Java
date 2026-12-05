package com.school.sptech.HaxaBack.controller;

import com.school.sptech.HaxaBack.dto.ServicoFuncRequestDto;
import com.school.sptech.HaxaBack.dto.ServicoFuncResponseDto;
import com.school.sptech.HaxaBack.service.ServicoFuncService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.school.sptech.HaxaBack.mapper.ServicoFuncMapper.toEntity;
import static com.school.sptech.HaxaBack.mapper.ServicoFuncMapper.toResponse;

@RestController
@RequestMapping("/servicos-funcionarios")
@Tag(name = "Serviço-Funcionário", description = "Gerenciamento dos serviços que cada funcionário faz")
public class ServicoFuncController {

    private final ServicoFuncService service;

    public ServicoFuncController(ServicoFuncService service) {
        this.service = service;
    }

    @GetMapping("/funcionario/{id}")
    public ResponseEntity<List<ServicoFuncResponseDto>> listarPorFuncionario(@PathVariable Integer id){
        return ResponseEntity.status(200).body(toResponse(service.listarPorFuncionario(id)));
    }

    @GetMapping("/servico/{id}")
    public ResponseEntity<List<ServicoFuncResponseDto>> listarPorServico(@PathVariable Integer id) {
        return ResponseEntity.status(200).body(toResponse(service.listarPorServico(id)));
    }

    @PostMapping
    public ResponseEntity<ServicoFuncResponseDto> associar(@Valid @RequestBody ServicoFuncRequestDto requestDto){
        return ResponseEntity.status(201).body(toResponse(service.associar(toEntity(requestDto), requestDto.getFuncionario(), requestDto.getServico())));
    }

    @PutMapping("/funcionario/{funcionarioId}/servico/{servicoId}")
    public ResponseEntity<ServicoFuncResponseDto> atualizar(@PathVariable Integer funcionarioId,
                                                            @PathVariable Integer servicoId,
                                                            @Valid @RequestBody ServicoFuncRequestDto requestDto){
        return ResponseEntity.status(200).body(toResponse(service.atualizar(funcionarioId, servicoId, toEntity(requestDto))));
    }

    @Transactional
    @DeleteMapping("/funcionario/{funcionarioId}/servico/{servicoId}")
    public ResponseEntity<Void> deletar(@PathVariable Integer funcionarioId,
                                        @PathVariable Integer servicoId){
        service.deletar(funcionarioId, servicoId);

        return ResponseEntity.status(204).build();
    }
}
