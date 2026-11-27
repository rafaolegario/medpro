package com.medpro.medpro.service;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.medpro.medpro.model.dto.DadosAgendamentoConsulta;
import com.medpro.medpro.model.dto.DadosCancelamentoConsulta;
import com.medpro.medpro.model.entity.Consulta;
import com.medpro.medpro.model.entity.Medico;
import com.medpro.medpro.model.entity.Paciente;
import com.medpro.medpro.repository.ConsultaRepository;
import com.medpro.medpro.repository.MedicoRepository;
import com.medpro.medpro.repository.PacienteRepository;

@Service
public class ConsultaService {

    private static final int DURACAO_CONSULTA_HORAS = 1;

    private final ConsultaRepository consultaRepository;
    private final PacienteRepository pacienteRepository;
    private final MedicoRepository medicoRepository;

    public ConsultaService(
            ConsultaRepository consultaRepository,
            PacienteRepository pacienteRepository,
            MedicoRepository medicoRepository) {
        this.consultaRepository = consultaRepository;
        this.pacienteRepository = pacienteRepository;
        this.medicoRepository = medicoRepository;
    }

    public Consulta agendar(DadosAgendamentoConsulta dados) {
        var dataHora = dados.dataHora();
        validarHorarioDaClinica(dataHora);

        var paciente = pacienteRepository.findById(dados.pacienteId())
                .orElseThrow(() -> new IllegalArgumentException("Paciente não encontrado"));

        if (!paciente.isAtivo()) {
            throw new IllegalArgumentException("Não é possível agendar consulta para paciente inativo");
        }

        var inicioDia = dataHora.toLocalDate().atStartOfDay();
        var fimDia = inicioDia.plusDays(1).minusNanos(1);

        if (consultaRepository.existsByPacienteIdAndDataHoraBetweenAndCanceladaFalse(
                paciente.getId(), inicioDia, fimDia)) {
            throw new IllegalArgumentException(
                    "Paciente já possui uma consulta agendada nesse dia");
        }

        Medico medico;

        if (dados.medicoId() != null) {
            medico = medicoRepository.findById(dados.medicoId())
                    .orElseThrow(() -> new IllegalArgumentException("Médico não encontrado"));
            validarMedico(medico);
            validarDisponibilidade(medico, dataHora);
        } else {
            medico = escolherMedicoDisponivel(dataHora);
        }

        return consultaRepository.save(new Consulta(paciente, medico, dataHora));
    }

    private void validarHorarioDaClinica(LocalDateTime dataHora) {
        if (dataHora.isBefore(LocalDateTime.now().plusMinutes(30))) {
            throw new IllegalArgumentException(
                    "A consulta deve ser agendada com pelo menos 30 minutos de antecedência");
        }

        var dia = dataHora.getDayOfWeek();
        var hora = dataHora.getHour();
        var minuto = dataHora.getMinute();

        if (dia == DayOfWeek.SUNDAY) {
            throw new IllegalArgumentException("A clínica não atende aos domingos");
        }

        if (hora < 7 || hora >= 19) {
            throw new IllegalArgumentException(
                    "O horário da clínica é das 07:00 às 19:00");
        }

        if (dataHora.plusHours(DURACAO_CONSULTA_HORAS).getHour() > 19
                || (dataHora.plusHours(DURACAO_CONSULTA_HORAS).getHour() == 19
                        && dataHora.plusHours(DURACAO_CONSULTA_HORAS).getMinute() > 0)) {
            throw new IllegalArgumentException(
                    "A consulta não pode terminar após o horário de funcionamento");
        }

        if (minuto != 0) {
            throw new IllegalArgumentException(
                    "As consultas devem iniciar em horários cheios");
        }
    }

    private void validarMedico(Medico medico) {
        if (!medico.isAtivo()) {
            throw new IllegalArgumentException("Não é possível agendar consulta com médico inativo");
        }
    }

    private Medico escolherMedicoDisponivel(LocalDateTime dataHora) {
        List<Medico> medicos = medicoRepository.findAllByAtivoTrue();
        Collections.shuffle(medicos);

        for (Medico medico : medicos) {
            if (estaDisponivel(medico, dataHora)) {
                return medico;
            }
        }

        throw new IllegalArgumentException(
                "Não há médico disponível para a data e horário informados");
    }

    private void validarDisponibilidade(Medico medico, LocalDateTime dataHora) {
        if (!estaDisponivel(medico, dataHora)) {
            throw new IllegalArgumentException(
                    "O médico já possui consulta agendada nesse horário");
        }
    }

    private boolean estaDisponivel(Medico medico, LocalDateTime dataHora) {
        var inicioBusca = dataHora.minusHours(DURACAO_CONSULTA_HORAS);
        var fimBusca = dataHora.plusHours(DURACAO_CONSULTA_HORAS);

        var consultas = consultaRepository.findAllByMedicoIdAndDataHoraBetweenAndCanceladaFalse(
                medico.getId(), inicioBusca, fimBusca);

        var fimNovaConsulta = dataHora.plusHours(DURACAO_CONSULTA_HORAS);

        return consultas.stream().noneMatch(consulta ->
                dataHora.isBefore(consulta.getDataHora().plusHours(DURACAO_CONSULTA_HORAS))
                        && consulta.getDataHora().isBefore(fimNovaConsulta));
    }

    @Transactional
    public void cancelar(DadosCancelamentoConsulta dados) {
        var consulta = consultaRepository.findById(dados.idConsulta())
                .orElseThrow(() -> new IllegalArgumentException("Consulta não encontrada"));

        if (!LocalDateTime.now().isBefore(consulta.getDataHora().minusHours(24))) {
            throw new IllegalArgumentException(
                    "Consulta não pode ser cancelada com menos de 24 horas de antecedência");
        }

        consulta.cancelar(dados.motivo());
    }
}
