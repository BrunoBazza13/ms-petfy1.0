package br.com.petfy.ms_pet.dto;

import br.com.petfy.ms_pet.model.Raca;
import br.com.petfy.ms_pet.model.Tutor;

import java.util.UUID;

public record PetResponseDto(UUID id,
                             String nome,
                             String porte,
                             int idade,
                             char sexo,
                             double peso,
                             String alergia,
                             String descricaoAlergia,
                             RacaDto raca
                             // DTO da Raça aninhado
                               ) {

    public PetResponseDto(UUID id, String nome) {
        // CORRETO: Chama o construtor principal com 9 argumentos,
        // usando valores padrão para os 7 campos restantes.
        this(id, nome,
                null,            // 3. porte (String)
                0,               // 4. idade (int)
                '\u0000',        // 5. sexo (char)
                0.0,             // 6. peso (double)
                null,        // 7. alergia (char)
                null,            // 8. descricaoAlergia (String)
                null             // 9. raca (RacaDto)
        );

    }


}
