package br.com.petfy.ms_authentication.client;

import br.com.petfy.ms_authentication.dto.EnderecoRequest;
import br.com.petfy.ms_authentication.dto.VeterinarioProfileResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.UUID;

@FeignClient(name = "MS-CLINICA")
public interface ClinicaClient {

    @PostMapping("/clinica/veterinarios")
    ResponseEntity<Void> criarPerfilVeterinario(VeterinarioProfileRequest request);
    record VeterinarioProfileRequest(String nomeClinica, String crmv, String uf, UUID usuarioId, String nomeVeterinario, String cnpj, EnderecoRequest endereco) {}


    @GetMapping("/clinica/veterinario/{usuarioId}")
    VeterinarioProfileResponse buscarPerfilVeterinario(@PathVariable("usuarioId") UUID usuarioId);

}
