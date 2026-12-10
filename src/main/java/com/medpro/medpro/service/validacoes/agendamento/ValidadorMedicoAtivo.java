package com.medpro.medpro.service.validacoes.agendamento;

import org.springframework.stereotype.Component;

import com.medpro.medpro.infra.exception.ValidacaoException;
import com.medpro.medpro.model.dto.DadosAgendamentoConsulta;
import com.medpro.medpro.repository.MedicoRepository;

@Component
public class ValidadorMedicoAtivo implements ValidadorAgendamentoDeConsulta {

    private final MedicoRepository medicoRepository;

    public ValidadorMedicoAtivo(MedicoRepository medicoRepository) {
        this.medicoRepository = medicoRepository;
    }

    @Override
    public void validar(DadosAgendamentoConsulta dados) {
        // médico opcional: quando não informado, o sistema escolhe um médico ativo
        if (dados.medicoId() == null) {
            return;
        }
        if (!medicoRepository.existsByIdAndAtivoTrue(dados.medicoId())) {
            throw new ValidacaoException("Consulta não pode ser agendada com médico inativo");
        }
    }
}
