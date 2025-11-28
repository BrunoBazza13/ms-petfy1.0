package br.com.petfy.ms_authentication.repository;

import br.com.petfy.ms_authentication.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<Usuario, UUID> {

    Usuario findByLogin(String login);



}
