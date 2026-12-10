package com.medpro.medpro.service;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.medpro.medpro.infra.exception.ValidacaoException;
import com.medpro.medpro.model.dto.DadosAgendamentoConsulta;
import com.medpro.medpro.model.dto.DadosCancelamentoConsulta;
import com.medpro.medpro.model.dto.DadosDetalhamentoConsulta;
import com.medpro.medpro.model.dto.DadosListagemConsulta;
import com.medpro.medpro.model.entity.Consulta;
import com.medpro.medpro.model.entity.Medico;
import com.medpro.medpro.repository.ConsultaRepository;
import com.medpro.medpro.repository.MedicoRepository;
import com.medpro.medpro.repository.PacienteRepository;
import com.medpro.medpro.service.validacoes.agendamento.ValidadorAgendamentoDeConsulta;
import com.medpro.medpro.service.validacoes.cancelamento.ValidadorCancelamentoDeConsulta;

import jakarta.persistence.EntityNotFoundException;

@Service
public class ConsultaService {

    private final ConsultaRepository consultaRepository;
    private final PacienteRepository pacienteRepository;
    private final MedicoRepository medicoRepository;
    private final List<ValidadorAgendamentoDeConsulta> validadoresAgendamento;
    private final List<ValidadorCancelamentoDeConsulta> validadoresCancelamento;

    public ConsultaService(
            ConsultaRepository consultaRepository,
            PacienteRepository pacienteRepository,
            MedicoRepository medicoRepository,
            List<ValidadorAgendamentoDeConsulta> validadoresAgendamento,
            List<ValidadorCancelamentoDeConsulta> validadoresCancelamento) {
        this.consultaRepository = consultaRepository;
        this.pacienteRepository = pacienteRepository;
        this.medicoRepository = medicoRepository;
        this.validadoresAgendamento = validadoresAgendamento;
        this.validadoresCancelamento = validadoresCancelamento;
    }

    @Transactional
    public DadosDetalhamentoConsulta agendar(DadosAgendamentoConsulta dados) {
        // ids inexistentes -> 404 (EntityNotFoundException)
        if (!pacienteRepository.existsById(dados.pacienteId())) {
            throw new EntityNotFoundException("Paciente não encontrado");
        }
        if (dados.medicoId() != null && !medicoRepository.existsById(dados.medicoId())) {
            throw new EntityNotFoundException("Médico não encontrado");
        }

        validadoresAgendamento.forEach(v -> v.validar(dados));

        var paciente = pacienteRepository.getReferenceById(dados.pacienteId());
        var medico = escolherMedico(dados);
        var consulta = consultaRepository.save(new Consulta(paciente, medico, dados.dataHora()));

        return new DadosDetalhamentoConsulta(consulta);
    }

    @Transactional(readOnly = true)
    public Page<DadosListagemConsulta> listar(Pageable paginacao) {
        return consultaRepository.findAll(paginacao).map(DadosListagemConsulta::new);
    }

    @Transactional(readOnly = true)
    public DadosDetalhamentoConsulta detalhar(Long id) {
        var consulta = consultaRepository.findById(id).orElseThrow(EntityNotFoundException::new);
        return new DadosDetalhamentoConsulta(consulta);
    }

    @Transactional
    public void cancelar(DadosCancelamentoConsulta dados) {
        var consulta = consultaRepository.findById(dados.idConsulta())
                .orElseThrow(EntityNotFoundException::new);

        validadoresCancelamento.forEach(v -> v.validar(consulta));

        consulta.cancelar(dados.motivo());
    }

    private Medico escolherMedico(DadosAgendamentoConsulta dados) {
        if (dados.medicoId() != null) {
            return medicoRepository.getReferenceById(dados.medicoId());
        }

        var disponiveis = medicoRepository.findMedicosDisponiveis(
                dados.dataHora().minus(Consulta.DURACAO),
                dados.dataHora().plus(Consulta.DURACAO));

        if (disponiveis.isEmpty()) {
            throw new ValidacaoException("Não há médico disponível na data/hora informada");
        }
        return disponiveis.get(ThreadLocalRandom.current().nextInt(disponiveis.size()));
    }
}
