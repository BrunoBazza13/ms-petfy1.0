package br.com.petfy.ms_authentication.service;

import br.com.petfy.ms_authentication.model.SecureToken;
import br.com.petfy.ms_authentication.model.Usuario;
import br.com.petfy.ms_authentication.repository.SecureTokenRepository;
import org.apache.commons.codec.binary.Base64;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.keygen.BytesKeyGenerator;
import org.springframework.security.crypto.keygen.KeyGenerators;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class DefaultSecureTokenService implements SecureTokenService{

    private static final BytesKeyGenerator DEFAULT_TOKEN_GENERATOR = KeyGenerators.secureRandom(64);

    // Configura o tempo de expiração do token (em minutos)
    @Value("${secure.token.validity.minutes:15}")
    private int tokenValidityInMinutes;

    @Autowired
    private SecureTokenRepository secureTokenRepository;

    @Override
    public SecureToken createSecureToken() {
        String tokenValue = new String(Base64.encodeBase64URLSafe(DEFAULT_TOKEN_GENERATOR.generateKey()), StandardCharsets.UTF_8);

        SecureToken secureToken = new SecureToken();
        secureToken.setToken(tokenValue);
        secureToken.setExperidAt(LocalDateTime.now().plusMinutes(tokenValidityInMinutes));
        secureToken.setRevoked(false);
        return secureToken;
    }

    @Override
    public void saveSecureToken(SecureToken token) {
        secureTokenRepository.save(token);
    }

    @Override
    public SecureToken findByToken(String token) {
        return secureTokenRepository.findByToken(token);
    }

    @Override
    public void removeToken(SecureToken token) {
        secureTokenRepository.delete(token);
    }

    @Override
    public void removeTokenByToken(String token) {
        secureTokenRepository.deleteByToken(token);
    }
}
