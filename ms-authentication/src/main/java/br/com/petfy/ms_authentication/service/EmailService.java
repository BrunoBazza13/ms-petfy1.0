package br.com.petfy.ms_authentication.service;

import br.com.petfy.ms_authentication.mailing.AccountVerificationEmailContext;
import br.com.petfy.ms_authentication.model.SecureToken;
import br.com.petfy.ms_authentication.model.Usuario;
import br.com.petfy.ms_authentication.repository.UserRepository;
import jakarta.mail.MessagingException;
import org.apache.commons.lang.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Objects;

@Service
public class EmailService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private br.com.petfy.ms_authentication.mailing.EmailService emailService;

    @Value("${app.base-url}")
    private String baseUrl;

    @Autowired
    private SecureTokenService tokenService;

     void sendVerificationEmail(Usuario user) throws MessagingException {
        // 1. Criar e salvar o token
        SecureToken secureToken = tokenService.createSecureToken();
        secureToken.setUsuario(user);
        tokenService.saveSecureToken(secureToken);

        // 2. Criar o contexto do e-mail (usando a versão modificada)
        AccountVerificationEmailContext emailContext = new AccountVerificationEmailContext();
        emailContext.init(user); // Define o template, assunto, destinatário, etc.
        emailContext.setToken(secureToken.getToken());
        emailContext.buildVerificationUrl(baseUrl, secureToken.getToken());

        // 3. Enviar o e-mail
        emailService.sendMail(emailContext);
    }

    public boolean verifyUser(String token) throws BadCredentialsException {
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

        if (BooleanUtils.isTrue(user.isAccountVerified())) {
            return true;
        }

        user.setAccountVerified(true);
        userRepository.save(user);
        tokenService.removeToken(secureToken);

        return true;
    }

}
