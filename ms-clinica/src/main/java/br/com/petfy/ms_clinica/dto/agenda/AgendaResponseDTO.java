package br.com.petfy.ms_clinica.dto.agenda;
import br.com.petfy.ms_clinica.model.Agenda;
import br.com.petfy.ms_clinica.model.Status;


import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

public record  AgendaResponseDTO(UUID id,
                                LocalDate data, // Campo separado para a data
                                LocalTime horario,
                                Status  status
                               ) {

    public AgendaResponseDTO(Agenda agenda) {
        this(
                agenda.getId(),
                agenda.getDataHoraInicio().toLocalDate(), // Extrai a data
                agenda.getDataHoraInicio().toLocalTime(), // Extrai o horário
                agenda.getStatus()
        );
    }

}
