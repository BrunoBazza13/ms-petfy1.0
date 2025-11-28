package br.com.petfy.ms_pet.dto;

import java.util.UUID;

public record DadosTutorLogin(UUID idTutor,
                              String nome,
                              String login) {
}
