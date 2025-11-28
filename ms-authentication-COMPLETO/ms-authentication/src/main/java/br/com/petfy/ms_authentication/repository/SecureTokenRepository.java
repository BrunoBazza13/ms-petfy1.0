package br.com.petfy.ms_authentication.repository;

import br.com.petfy.ms_authentication.model.SecureToken;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SecureTokenRepository extends JpaRepository<SecureToken, UUID> {

    SecureToken findByToken(String token);

    @Transactional
    void deleteByToken(String token);

}
