package br.com.petfy.ms_authentication.dto;

import java.util.UUID;

public record PetResponse(UUID id,
                          String nome,
                          String especie,
                          String raca) {
}
