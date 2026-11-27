package com.medpro.medpro.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.medpro.medpro.model.entity.Consulta;

public interface ConsultaRepository extends JpaRepository<Consulta, Long> {

    boolean existsByPacienteIdAndDataHoraBetween(
            Long pacienteId,
            LocalDateTime inicio,
            LocalDateTime fim);

    List<Consulta> findAllByMedicoIdAndDataHoraBetween(
            Long medicoId,
            LocalDateTime inicio,
            LocalDateTime fim);
}
