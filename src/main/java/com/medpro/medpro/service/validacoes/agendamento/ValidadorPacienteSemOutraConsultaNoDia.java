package com.medpro.medpro.service.validacoes.agendamento;

import org.springframework.stereotype.Component;

import com.medpro.medpro.infra.exception.ValidacaoException;
import com.medpro.medpro.model.dto.DadosAgendamentoConsulta;
import com.medpro.medpro.repository.ConsultaRepository;

@Component
public class ValidadorPacienteSemOutraConsultaNoDia implements ValidadorAgendamentoDeConsulta {

    private final ConsultaRepository consultaRepository;

    public ValidadorPacienteSemOutraConsultaNoDia(ConsultaRepository consultaRepository) {
        this.consultaRepository = consultaRepository;
    }

    @Override
    public void validar(DadosAgendamentoConsulta dados) {
        var inicioDoDia = dados.dataHora().toLocalDate().atStartOfDay();
        var inicioDoDiaSeguinte = inicioDoDia.plusDays(1);

        if (consultaRepository.pacientePossuiConsultaNoPeriodo(
                dados.pacienteId(), inicioDoDia, inicioDoDiaSeguinte)) {
            throw new ValidacaoException("Paciente já possui uma consulta agendada nesse dia");
        }
    }
}
