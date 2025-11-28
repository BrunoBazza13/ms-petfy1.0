package br.com.petfy.ms_authentication.client;

import br.com.petfy.ms_authentication.dto.PetResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.UUID;

@FeignClient(name = "MS-PET")
public interface TutorClint {

    @PostMapping("/pets/tutores")
    ResponseEntity<Void> criarPerfilTutor(@RequestBody TutorRequest tutorCadastroRequest);
    record TutorRequest(String nome,  UUID usuarioId) {}

    @GetMapping("/pets/por-usuario")
    List<PetResponse> buscarPetsPorUsuario(@PathVariable("usuarioId") UUID usuarioId);

}
