package com.medpro.medpro.service.validacoes.agendamento;

import java.time.DayOfWeek;
import java.time.LocalTime;

import org.springframework.stereotype.Component;

import com.medpro.medpro.infra.exception.ValidacaoException;
import com.medpro.medpro.model.dto.DadosAgendamentoConsulta;
import com.medpro.medpro.model.entity.Consulta;

/**
 * Clínica funciona de segunda a sábado, das 07:00 às 19:00.
 * Como a consulta dura 1 hora, o último início possível é 18:00.
 */
@Component
public class ValidadorHorarioFuncionamentoClinica implements ValidadorAgendamentoDeConsulta {

    private static final LocalTime ABERTURA = LocalTime.of(7, 0);
    private static final LocalTime FECHAMENTO = LocalTime.of(19, 0);

    @Override
    public void validar(DadosAgendamentoConsulta dados) {
        var dataHora = dados.dataHora();
        var inicio = dataHora.toLocalTime();
        var ultimoInicio = FECHAMENTO.minus(Consulta.DURACAO);

        if (dataHora.getDayOfWeek() == DayOfWeek.SUNDAY) {
            throw new ValidacaoException("A clínica não funciona aos domingos");
        }
        if (inicio.isBefore(ABERTURA) || inicio.isAfter(ultimoInicio)) {
            throw new ValidacaoException(
                    "Consulta fora do horário de funcionamento da clínica (07:00 às 19:00, duração de 1 hora)");
        }
    }
}
