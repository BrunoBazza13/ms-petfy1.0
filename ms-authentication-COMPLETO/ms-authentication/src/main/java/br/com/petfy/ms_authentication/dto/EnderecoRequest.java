package br.com.petfy.ms_authentication.dto;

import jakarta.validation.constraints.NotBlank;

public record EnderecoRequest(@NotBlank String logradouro,
                              @NotBlank String numero,
                              @NotBlank String cidade,
                              @NotBlank String uf,
                              @NotBlank String cep) {
}
