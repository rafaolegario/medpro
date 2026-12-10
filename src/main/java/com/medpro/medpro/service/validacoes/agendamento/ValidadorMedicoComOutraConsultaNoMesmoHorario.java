package com.medpro.medpro.service.validacoes.agendamento;

import org.springframework.stereotype.Component;

import com.medpro.medpro.infra.exception.ValidacaoException;
import com.medpro.medpro.model.dto.DadosAgendamentoConsulta;
import com.medpro.medpro.model.entity.Consulta;
import com.medpro.medpro.repository.ConsultaRepository;

/**
 * Como cada consulta dura 1 hora, o médico está ocupado se tiver outra consulta
 * começando menos de 1 hora antes ou depois do horário solicitado.
 */
@Component
public class ValidadorMedicoComOutraConsultaNoMesmoHorario implements ValidadorAgendamentoDeConsulta {

    private final ConsultaRepository consultaRepository;

    public ValidadorMedicoComOutraConsultaNoMesmoHorario(ConsultaRepository consultaRepository) {
        this.consultaRepository = consultaRepository;
    }

    @Override
    public void validar(DadosAgendamentoConsulta dados) {
        if (dados.medicoId() == null) {
            return;
        }
        var inicio = dados.dataHora().minus(Consulta.DURACAO);
        var fim = dados.dataHora().plus(Consulta.DURACAO);

        if (consultaRepository.medicoPossuiConsultaEntre(dados.medicoId(), inicio, fim)) {
            throw new ValidacaoException("Médico já possui outra consulta agendada nesse horário");
        }
    }
}
