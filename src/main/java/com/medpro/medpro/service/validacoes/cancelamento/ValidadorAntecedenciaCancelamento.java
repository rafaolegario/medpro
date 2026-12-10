package com.medpro.medpro.service.validacoes.cancelamento;

import java.time.Duration;
import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

import com.medpro.medpro.infra.exception.ValidacaoException;
import com.medpro.medpro.model.entity.Consulta;

@Component
public class ValidadorAntecedenciaCancelamento implements ValidadorCancelamentoDeConsulta {

    private static final long ANTECEDENCIA_MINIMA_HORAS = 24;

    @Override
    public void validar(Consulta consulta) {
        var diferenca = Duration.between(LocalDateTime.now(), consulta.getDataHora());

        if (diferenca.toHours() < ANTECEDENCIA_MINIMA_HORAS) {
            throw new ValidacaoException(
                    "A consulta só pode ser cancelada com antecedência mínima de 24 horas");
        }
    }
}
