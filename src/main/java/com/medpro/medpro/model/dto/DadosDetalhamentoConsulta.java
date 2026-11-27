package com.medpro.medpro.model.dto;

import java.time.LocalDateTime;

import com.medpro.medpro.model.entity.Consulta;

public record DadosDetalhamentoConsulta(
        Long id,
        Long pacienteId,
        String paciente,
        Long medicoId,
        String medico,
        LocalDateTime dataHora) {

    public DadosDetalhamentoConsulta(Consulta consulta) {
        this(
                consulta.getId(),
                consulta.getPaciente().getId(),
                consulta.getPaciente().getNome(),
                consulta.getMedico().getId(),
                consulta.getMedico().getNome(),
                consulta.getDataHora());
    }
}
