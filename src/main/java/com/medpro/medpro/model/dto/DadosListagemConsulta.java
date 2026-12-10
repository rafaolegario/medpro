package com.medpro.medpro.model.dto;

import java.time.LocalDateTime;

import com.medpro.medpro.enums.MotivoCancelamento;
import com.medpro.medpro.model.entity.Consulta;

public record DadosListagemConsulta(
        Long id,
        Long pacienteId,
        String paciente,
        Long medicoId,
        String medico,
        LocalDateTime dataHora,
        boolean cancelada,
        MotivoCancelamento motivoCancelamento) {

    public DadosListagemConsulta(Consulta consulta) {
        this(
                consulta.getId(),
                consulta.getPaciente().getId(),
                consulta.getPaciente().getNome(),
                consulta.getMedico().getId(),
                consulta.getMedico().getNome(),
                consulta.getDataHora(),
                consulta.isCancelada(),
                consulta.getMotivoCancelamento());
    }
}
