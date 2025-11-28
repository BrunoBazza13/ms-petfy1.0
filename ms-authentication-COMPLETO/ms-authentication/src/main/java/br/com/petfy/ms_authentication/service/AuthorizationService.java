package br.com.petfy.ms_authentication.service;

import br.com.petfy.ms_authentication.model.Usuario;
import br.com.petfy.ms_authentication.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class AuthorizationService implements UserDetailsService {

    @Autowired
    UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Usuario usuario = (Usuario) userRepository.findByLogin(username);

        // 2. Faz a checagem de "não nulo" (já que não é Optional)
        if (usuario == null) {
            throw new UsernameNotFoundException("Usuário não encontrado com o login: " + username);
        }

        // 3. --- A CORREÇÃO MAIS IMPORTANTE ---
        // Retorna o PRÓPRIO objeto 'usuario' do banco.
        // É este objeto que tem o método .isEnabled() que verifica o 'accountVerified'.
        // NÃO crie um 'new User(...)' genérico do Spring aqui.
        return usuario;
    }
}
