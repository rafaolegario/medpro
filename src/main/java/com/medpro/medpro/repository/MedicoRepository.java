package com.medpro.medpro.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.medpro.medpro.model.entity.Medico;

public interface MedicoRepository extends JpaRepository<Medico, Long> {

    Page<Medico> findAllByAtivoTrue(Pageable paginacao);

    Optional<Medico> findByIdAndAtivoTrue(Long id);

    boolean existsByIdAndAtivoTrue(Long id);

    /** Médicos ativos sem consulta (não cancelada) começando estritamente entre inicio e fim. */
    @Query("""
            SELECT m FROM Medico m
            WHERE m.ativo = true
              AND m.id NOT IN (
                  SELECT c.medico.id FROM Consulta c
                  WHERE c.cancelada = false
                    AND c.dataHora > :inicio AND c.dataHora < :fim
              )
            """)
    List<Medico> findMedicosDisponiveis(
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim);
}
