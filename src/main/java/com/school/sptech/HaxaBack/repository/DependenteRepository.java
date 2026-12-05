package com.school.sptech.HaxaBack.repository;

import com.school.sptech.HaxaBack.entity.Dependente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DependenteRepository extends JpaRepository<Dependente, Dependente.DependenteId> {
    Optional<Dependente> findByIdDependentesAndUsuarioId(Integer idDependentes, Integer usuarioId);

    List<Dependente> findByUsuarioId(Integer usuarioId);
}