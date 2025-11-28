package br.com.petfy.ms_agendamento.dto;

import br.com.petfy.ms_agendamento.model.StatusAgendamento;
import br.com.petfy.ms_agendamento.model.TipoAgendamento;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

public record AgendamentoDetalhadoDto(UUID idAgendamento,
                                      br.com.petfy.ms_agendamento.model.StatusAgendamento status,
                                      LocalDate data, // Separado
                                      LocalTime horario, // Separado
                                      TipoAgendamento tipoAgendamento,
                                      String nomePet,
                                      String nomeVeterinario,
                                      String nomeClinica) {

    public AgendamentoDetalhadoDto(
            UUID agendamentoId,
            StatusAgendamento status,
            LocalDateTime dataHoraCompleta, // Recebemos o LocalDateTime
            TipoAgendamento tipoAgendamento,
            String nomePet,
            String nomeVeterinario,
            String nomeClinica) {

        // Chamamos o construtor principal, extraindo LocalDate e LocalTime
        this(
                agendamentoId,
                status,
                dataHoraCompleta != null ? dataHoraCompleta.toLocalDate() : null, // Extração da Data
                dataHoraCompleta != null ? dataHoraCompleta.toLocalTime() : null, // Extração do Horário
                tipoAgendamento,
                nomePet,
                nomeVeterinario,
                nomeClinica
        );
    }


}
