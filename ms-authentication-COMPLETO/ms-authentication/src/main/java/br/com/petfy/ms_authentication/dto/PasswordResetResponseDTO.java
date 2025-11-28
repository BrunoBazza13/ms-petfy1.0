package br.com.petfy.ms_authentication.dto;

public record PasswordResetResponseDTO(
        String message,
        boolean success
) {
}
