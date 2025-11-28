package br.com.petfy.ms_authentication.dto;

public record VeterinarioProfileResponse(String nomeVeterinario,
                                         String crmv,
                                         String uf,
                                         String nomeClinica) {
}
