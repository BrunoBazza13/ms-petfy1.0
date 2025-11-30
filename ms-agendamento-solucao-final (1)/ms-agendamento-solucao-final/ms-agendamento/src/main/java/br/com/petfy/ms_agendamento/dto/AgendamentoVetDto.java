package br.com.petfy.ms_agendamento.dto;

import br.com.petfy.ms_agendamento.model.StatusAgendamento;
import br.com.petfy.ms_agendamento.model.TipoAgendamento;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

public record AgendamentoVetDto(UUID idAgendamento,
                                UUID petId,
                                String nomePet,
                                String nomeTutor,
                                //String nomeClinica,
                                LocalDate dataHora,
                                LocalTime horario,
                                StatusAgendamento status,
                                TipoAgendamento tipoAgendamento,
                                UUID guiaId,
                                String guiaNome) {


    public AgendamentoVetDto(
            UUID idAgendamento,
            UUID petId,
            String nomePet,
            String nomeTutor,
       //     String nomeClinica,
            LocalDateTime dataHoraCompleta, // Recebe o LocalDateTime original
            StatusAgendamento status,
            TipoAgendamento tipoAgendamento,
            UUID guiaId,
            String guiaNome
    ) {
        // Chama o construtor principal, fazendo a separação dos campos
        this(
                idAgendamento,
                petId,
                nomePet,
                nomeTutor,
              //  nomeClinica,
                dataHoraCompleta != null ? dataHoraCompleta.toLocalDate() : null, // Extrai a data
                dataHoraCompleta != null ? dataHoraCompleta.toLocalTime() : null, // Extrai a hora
                status,
                tipoAgendamento,
                guiaId,
                guiaNome

        );
    }


}
