package br.com.petfy.ms_clinica.dto.cadastrocompleto;

import br.com.petfy.ms_clinica.model.Endereco;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record ClinicaProfileRequest(String nomeClinica,
                                    String cnpj,
                                    Endereco endereco,
                                    String nomeVeterinario,
                                    String crmv,
                                    String uf,
                                    UUID usuarioId) {
}
