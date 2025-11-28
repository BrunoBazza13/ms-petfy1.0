package br.com.petfy.ms_procimento.service;

import br.com.petfy.ms_procimento.client.ClinicaClint;
import br.com.petfy.ms_procimento.dto.VacinaResponseDto;
import br.com.petfy.ms_procimento.model.GuiaVacina;
import br.com.petfy.ms_procimento.repository.GuiaVacinaRepository;
import br.com.petfy.ms_procimento.repository.VacinasRespository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class VacinaService {

    @Autowired
    private GuiaVacinaRepository guiaVacinaRepository;

    @Autowired
    private ClinicaClint clinicaClint;

    public List<VacinaResponseDto> listarVacinasDoPet(UUID petId) {
        // 1. Busca só as Guias de Vacina
        List<GuiaVacina> guias = guiaVacinaRepository.buscarVacinasPorPet(petId);

        if (guias.isEmpty()) return Collections.emptyList();

        // 2. Coleta IDs dos Vets
        List<UUID> vetIds = guias.stream()
                .map(g -> g.getProntuario().getVeterinarioId())
                .distinct()
                .toList();

        // 3. Busca nomes dos Vets
        Map<UUID, String> nomesVets = clinicaClint.findVeterinariosByIds(vetIds).stream()
                .collect(Collectors.toMap(v -> v.id(), v -> v.nome()));

        // 4. Monta o DTO
        return guias.stream().map(guia -> {
            UUID vetId = guia.getProntuario().getVeterinarioId();
            String nomeVet = nomesVets.getOrDefault(vetId, "Veterinário não encontrado");

            return new VacinaResponseDto(
                    guia.getVacina().getId(),      // Acesso direto à vacina!
                    guia.getVacina().getNome(),
                    nomeVet
              //      guia.getLocalDate(),           // Data da aplicação (herdado de Guia)
              //      guia.getDataRevacinacao(),     // Específico de GuiaVacina

                    // Se a observação estiver no Prontuario ou na Guia genérica
             //       "Observação indisponível"
            //        guia.getLote()                 // Específico de GuiaVacina
            );
        }).collect(Collectors.toList());
    }

}
