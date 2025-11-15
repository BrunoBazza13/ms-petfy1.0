package br.com.petfy.ms_clinica.dto.clinica;

import br.com.petfy.ms_clinica.dto.veterinatiodto.VeterinarioResponseDTO;
import br.com.petfy.ms_clinica.model.Endereco;
import br.com.petfy.ms_clinica.model.Veterinario;

import java.util.List;
import java.util.UUID;

public record ClinicaProximaDTO(UUID id, String nome, Endereco endereco, List<VeterinarioResponseDTO> veterinarios, String distancia) {
}
