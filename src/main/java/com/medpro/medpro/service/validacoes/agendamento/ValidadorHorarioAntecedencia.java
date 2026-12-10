package com.medpro.medpro.service.validacoes.agendamento;

import java.time.Duration;
import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

import com.medpro.medpro.infra.exception.ValidacaoException;
import com.medpro.medpro.model.dto.DadosAgendamentoConsulta;

@Component
public class ValidadorHorarioAntecedencia implements ValidadorAgendamentoDeConsulta {

    private static final long ANTECEDENCIA_MINIMA_MINUTOS = 30;

    @Override
    public void validar(DadosAgendamentoConsulta dados) {
        var agora = LocalDateTime.now();
        var diferenca = Duration.between(agora, dados.dataHora()).toMinutes();

        if (diferenca < ANTECEDENCIA_MINIMA_MINUTOS) {
            throw new ValidacaoException(
                    "A consulta deve ser agendada com antecedência mínima de 30 minutos");
        }
    }
}
