package com.medpro.medpro.service.validacoes.cancelamento;

import org.springframework.stereotype.Component;

import com.medpro.medpro.infra.exception.ValidacaoException;
import com.medpro.medpro.model.entity.Consulta;

@Component
public class ValidadorConsultaJaCancelada implements ValidadorCancelamentoDeConsulta {

    @Override
    public void validar(Consulta consulta) {
        if (consulta.isCancelada()) {
            throw new ValidacaoException("Consulta já está cancelada");
        }
    }
}
