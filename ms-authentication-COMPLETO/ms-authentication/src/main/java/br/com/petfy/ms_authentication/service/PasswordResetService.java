package br.com.petfy.ms_authentication.service;

import br.com.petfy.ms_authentication.mailing.PasswordResetEmailContext;
import br.com.petfy.ms_authentication.model.SecureToken;
import br.com.petfy.ms_authentication.model.Usuario;
import br.com.petfy.ms_authentication.repository.UserRepository;
import jakarta.mail.MessagingException;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Objects;

@Service
public class PasswordResetService {

    private static final Logger log = LoggerFactory.getLogger(PasswordResetService.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private br.com.petfy.ms_authentication.mailing.EmailService emailService;

    @Autowired
    private SecureTokenService tokenService;

    @Value("${app.base-url}")
    private String baseUrl;

    /**
     * Solicita redefinição de senha enviando email com token
     */
    public void requestPasswordReset(String email) throws MessagingException {
        Usuario usuario = userRepository.findByLogin(email);
        
        if (usuario == null) {
            // Por segurança, não revelamos se o email existe ou não
            // Mas logamos internamente
            log.warn("Tentativa de redefinição de senha para email não cadastrado: {}", email);
            return; // Retorna silenciosamente
        }

        // Cria e salva o token
        SecureToken secureToken = tokenService.createSecureToken();
        secureToken.setUsuario(usuario);
        tokenService.saveSecureToken(secureToken);

        // Cria o contexto do e-mail
        PasswordResetEmailContext emailContext = new PasswordResetEmailContext();
        emailContext.init(usuario);
        emailContext.setToken(secureToken.getToken());
        emailContext.buildResetUrl(baseUrl, secureToken.getToken());

        // Envia o e-mail
        emailService.sendMail(emailContext);
        
        log.info("Email de redefinição de senha enviado para: {}", email);
    }

    /**
     * Valida se o token de redefinição é válido
     */
    public boolean validatePasswordResetToken(String token) throws BadCredentialsException {
        SecureToken secureToken = tokenService.findByToken(token);

        if (Objects.isNull(secureToken) || !token.equals(secureToken.getToken()) || secureToken.isRevoked()) {
            throw new BadCredentialsException("Token não encontrado ou inválido");
        }

        if (secureToken.getExperidAt().isBefore(LocalDateTime.now())) {
            throw new BadCredentialsException("Token expirou");
        }

        Usuario user = userRepository.findById(secureToken.getUsuario().getId()).orElse(null);
        if (Objects.isNull(user)) {
            throw new BadCredentialsException("Usuário associado ao token não encontrado");
        }

        return true;
    }

    /**
     * Busca usuário pelo token de redefinição
     */
    public Usuario getUserByPasswordResetToken(String token) {
        SecureToken secureToken = tokenService.findByToken(token);
        if (Objects.isNull(secureToken)) {
            return null;
        }
        return secureToken.getUsuario();
    }

    /**
     * Redefine a senha do usuário
     */
    @Transactional
    public void resetPassword(String token, String newPassword) throws BadCredentialsException {
        // 1. Valida o token
        validatePasswordResetToken(token);

        // 2. Busca o usuário pelo token
        Usuario usuario = getUserByPasswordResetToken(token);
        
        if (usuario == null) {
            throw new BadCredentialsException("Usuário não encontrado");
        }

        // 3. Atualiza a senha
        String encryptedPassword = passwordEncoder.encode(newPassword);
        usuario.setPassword(encryptedPassword);
        userRepository.save(usuario);

        // 4. Remove o token usado (para que não possa ser reutilizado)
        SecureToken secureToken = tokenService.findByToken(token);
        if (secureToken != null) {
            tokenService.removeToken(secureToken);
        }

        log.info("Senha redefinida com sucesso para o usuário: {}", usuario.getLogin());
    }
}
