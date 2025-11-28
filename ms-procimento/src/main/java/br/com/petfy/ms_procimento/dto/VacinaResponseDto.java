package br.com.petfy.ms_procimento.dto;

import java.time.LocalDate;
import java.util.UUID;

public record VacinaResponseDto(UUID id,// ID da Guia (do histórico), para poder editar/apagar se precisar
                                String nomeVacina,      // Ex: "V10", "Raiva"
                               // LocalDate dataAplicacao,// Quando tomou
                               // LocalDate dataRevacinacao, // Quando vence (Importante para alertas!)
                                String nomeVeterinario){ // Nome do médico que aplicou
                               // String lote,            // Número do lote (segurança sanitária)
                              //  String observacao) {
}
