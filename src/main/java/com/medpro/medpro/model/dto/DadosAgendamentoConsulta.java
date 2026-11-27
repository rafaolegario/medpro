package com.medpro.medpro.model.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotNull;

public record DadosAgendamentoConsulta(
        @NotNull Long pacienteId,
        Long medicoId,
        @NotNull LocalDateTime dataHora) {
}
