package br.com.petfy.ms_authentication.dto;

import br.com.petfy.ms_authentication.model.UserRole;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CadastroCompletoRequest(// Dados do Usuário (para ms-authentication)
                                      @NotBlank String nomeVeterinario,
                                      @NotBlank String login,
                                      @NotBlank String password,
                                      @NotBlank String crmv,
                                      @NotBlank String uf,

                                      // Dados da Clínica (para ms-clinica)
                                      @NotBlank String nomeClinica,
                                      @NotBlank String cnpj,
                                      @NotNull EnderecoRequest endereco,
                                                UserRole role) {
}
