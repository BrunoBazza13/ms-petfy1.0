package br.com.petfy.ms_authentication.controller;

import br.com.petfy.ms_authentication.dto.ForgotPasswordRequestDTO;
import br.com.petfy.ms_authentication.dto.PasswordResetResponseDTO;
import br.com.petfy.ms_authentication.dto.ResetPasswordRequestDTO;
import br.com.petfy.ms_authentication.service.PasswordResetService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.thymeleaf.util.StringUtils;

@Controller
@RequestMapping("/auth/password-reset")
public class PasswordResetController {

    @Autowired
    private PasswordResetService passwordResetService;

    /**
     * Endpoint para solicitar redefinição de senha
     * Envia um email com link para redefinir a senha
     *
     * POST /auth/password-reset/request
     * Body: { "email": "usuario@exemplo.com" }
     */
    @ResponseBody
    @PostMapping("/request")
    public ResponseEntity<PasswordResetResponseDTO> forgotPassword(@RequestBody @Valid ForgotPasswordRequestDTO request) {
        try {
            // ✅ CORRETO: Usa requestPasswordReset (não resetPassword)
            passwordResetService.requestPasswordReset(request.email());

            return ResponseEntity.ok(new PasswordResetResponseDTO(
                    "Se o email estiver cadastrado, você receberá instruções para redefinir sua senha.",
                    true
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new PasswordResetResponseDTO("Erro ao processar solicitação: " + e.getMessage(), false));
        }
    }

    /**
     * Endpoint para validar o token de redefinição (opcional, para validação no frontend)
     *
     * GET /auth/password-reset/validate?token={token}
     */
    @ResponseBody
    @GetMapping("/validate")
    public ResponseEntity<PasswordResetResponseDTO> validateResetToken(@RequestParam String token) {
        try {
            passwordResetService.validatePasswordResetToken(token);
            return ResponseEntity.ok(new PasswordResetResponseDTO("Token válido", true));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new PasswordResetResponseDTO(e.getMessage(), false));
        }
    }

    /**
     * Endpoint para redefinir a senha com o token (API JSON)
     *
     * POST /auth/password-reset/confirm
     * Body: { "token": "abc123...", "newPassword": "NovaSenha@123" }
     */
    @ResponseBody
    @PostMapping("/confirm")
    public ResponseEntity<PasswordResetResponseDTO> resetPassword(@RequestBody @Valid ResetPasswordRequestDTO request) {
        try {
            passwordResetService.resetPassword(request.token(), request.newPassword());
            return ResponseEntity.ok(new PasswordResetResponseDTO("Senha redefinida com sucesso!", true));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new PasswordResetResponseDTO("Erro ao redefinir senha: " + e.getMessage(), false));
        }
    }

    /**
     * ✅ CORRIGIDO: Página HTML com formulário para redefinir senha
     * Esta é a página que o usuário vê quando clica no link do email
     *
     * GET /auth/password-reset/confirm?token={token}
     *
     * IMPORTANTE: Retorna "resetPasswordForm" (formulário) e NÃO "passwordResetSuccessful" (sucesso)
     */
    @GetMapping("/confirm")
    public String showResetPasswordForm(@RequestParam(required = false) String token,
                                        Model model,
                                        final RedirectAttributes redirectAttributes) {

        // Valida se o token foi fornecido
        if (StringUtils.isEmpty(token)) {
            redirectAttributes.addFlashAttribute("error", "Token inválido ou ausente.");
            return "redirect:/login";
        }

        try {
            // Valida o token antes de mostrar a página
            passwordResetService.validatePasswordResetToken(token);

            // Passa o token para a página HTML
            model.addAttribute("token", token);

            // ✅ CORRETO: Retorna o FORMULÁRIO (não a página de sucesso)
            return "resetPasswordForm";

        } catch (Exception e) {
            // Se o token for inválido, redireciona com mensagem de erro
            redirectAttributes.addFlashAttribute("error", "Token inválido ou expirado: " + e.getMessage());
            return "redirect:/login";
        }
    }
}