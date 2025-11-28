package br.com.petfy.ms_authentication.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ResetPasswordRequestDTO(
        @NotBlank(message = "Token é obrigatório")
        String token,
        
        @NotBlank(message = "Nova senha é obrigatória")
        @Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&#])[A-Za-z\\d@$!%*?&#]{8,}$",
            message = "A senha deve ter pelo menos 8 caracteres, contendo letra maiúscula, minúscula, número e caractere especial"
        )
        String newPassword
) {
}
