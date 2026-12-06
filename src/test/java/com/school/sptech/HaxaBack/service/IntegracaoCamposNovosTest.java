package com.school.sptech.HaxaBack.service;

import com.school.sptech.HaxaBack.dto.DependenteRequestDto;
import com.school.sptech.HaxaBack.dto.ServicoRequestDto;
import com.school.sptech.HaxaBack.entity.Servico;
import com.school.sptech.HaxaBack.mapper.DependenteMapper;
import com.school.sptech.HaxaBack.mapper.ServicoMapper;
import com.school.sptech.HaxaBack.repository.ServicoRepository;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class IntegracaoCamposNovosTest {
    @Test void nascimentoEObrigatorioNaoFuturoEPercorreOsMappers() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            var request = new DependenteRequestDto("Lucas Silva", "Filho", 1);
            assertTrue(validator.validate(request).stream().anyMatch(v -> v.getPropertyPath().toString().equals("dataNascimento")));
            request.setDataNascimento(LocalDate.now().plusDays(1));
            assertTrue(validator.validate(request).stream().anyMatch(v -> v.getPropertyPath().toString().equals("dataNascimento")));
            request.setDataNascimento(LocalDate.of(2015, 5, 10));
            assertTrue(validator.validate(request).isEmpty());
            var entity = DependenteMapper.toEntity(request);
            entity.setIdDependentes(9); entity.setUsuarioId(1);
            assertEquals(request.getDataNascimento(), DependenteMapper.toResponse(entity).getDataNascimento());
        }
    }
    @Test void descricaoEDestaquePercorremOsMappers() {
        var request = new ServicoRequestDto();
        request.setTipoServico("Corte Masculino"); request.setValor(new BigDecimal("50.00"));
        request.setDescricao("Corte e acabamento"); request.setDestaque(true);
        var response = ServicoMapper.toDto(ServicoMapper.toEntity(request));
        assertEquals(request.getDescricao(), response.getDescricao());
        assertEquals(true, response.getDestaque());
    }
    @Test void bloqueiaQuartoDestaqueMasPermiteEditarUmJaSelecionado() {
        var repository = mock(ServicoRepository.class);
        var service = new ServicoService(repository);
        var item = new Servico(); item.setTipoServico("Corte"); item.setValor(BigDecimal.TEN); item.setDestaque(true);
        when(repository.countByDestaqueTrue()).thenReturn(3L);
        assertEquals(409, assertThrows(ResponseStatusException.class, () -> service.cadastrarServico(item)).getStatusCode().value());
        verify(repository, never()).save(any());
        when(repository.existsById(9)).thenReturn(true);
        when(repository.findById(9)).thenReturn(Optional.of(item));
        when(repository.save(any(Servico.class))).thenAnswer(call -> call.getArgument(0));
        assertEquals(9, service.atualizarServico(9, item).getIdServico());
    }
}
