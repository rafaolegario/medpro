package com.medpro.medpro.repository;

import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.medpro.medpro.model.entity.Consulta;

public interface ConsultaRepository extends JpaRepository<Consulta, Long> {

    @Override
    @EntityGraph(attributePaths = { "paciente", "medico" })
    Page<Consulta> findAll(Pageable paginacao);

    @Query("""
            SELECT COUNT(c) > 0 FROM Consulta c
            WHERE c.paciente.id = :pacienteId
              AND c.cancelada = false
              AND c.dataHora >= :inicio AND c.dataHora < :fim
            """)
    boolean pacientePossuiConsultaNoPeriodo(
            @Param("pacienteId") Long pacienteId,
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim);

    /** Consultas que começam estritamente entre inicio e fim (exclusivos). */
    @Query("""
            SELECT COUNT(c) > 0 FROM Consulta c
            WHERE c.medico.id = :medicoId
              AND c.cancelada = false
              AND c.dataHora > :inicio AND c.dataHora < :fim
            """)
    boolean medicoPossuiConsultaEntre(
            @Param("medicoId") Long medicoId,
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim);
}
