package br.com.petfy.ms_agendamento.dto;

import java.util.UUID;

public record GuiaResumoDto(
        UUID id,
        String tipo,  // "VACINA" ou "EXAME"
        String nome   // Nome da vacina ou do exame
) {
}
