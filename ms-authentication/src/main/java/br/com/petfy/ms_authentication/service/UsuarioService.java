package br.com.petfy.ms_authentication.service;

import br.com.petfy.ms_authentication.client.ClinicaClient;
import br.com.petfy.ms_authentication.client.TutorClint;
import br.com.petfy.ms_authentication.client.ValidacaoClient;
import br.com.petfy.ms_authentication.dto.*;
import br.com.petfy.ms_authentication.mailing.AccountVerificationEmailContext;
import br.com.petfy.ms_authentication.model.SecureToken;
import br.com.petfy.ms_authentication.model.UserRole;
import br.com.petfy.ms_authentication.model.Usuario;
import br.com.petfy.ms_authentication.repository.UserRepository;
import ch.qos.logback.classic.Logger;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.mail.MessagingException;
import jakarta.transaction.Transactional;
import org.apache.commons.lang.BooleanUtils;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.thymeleaf.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
public class UsuarioService {

    private static final Logger log = (Logger) LoggerFactory.getLogger(UsuarioService.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ValidacaoClient validacaoClient;

    @Autowired
    private ClinicaClient clinicaClient;

    @Autowired
    private TutorClint tutorClint;

    @Autowired
    private EmailService emailService;

    @Transactional // Garante o rollback se der erro
    public Usuario cadastrarTutor(TutorCadastroRequest dados, boolean comErro) throws Exception {

        // 1. Primeiro criamos o Usuário de Autenticação (Localmente)
        // Fazemos isso antes para gerar o UUID (id) que vamos enviar para o perfil
        Usuario usuarioSalvo = criarUsuario(dados.login(), dados.password(), dados.role());

        var requestPerfil = new TutorClint.TutorRequest(
                dados.nome(),
                usuarioSalvo.getId());

        try {
            tutorClint.criarPerfilTutor(requestPerfil);

        } catch (Exception e) {

            throw new RuntimeException("Falha ao criar perfil do Tutor no ms-pet. O cadastro foi cancelado. Causa: " + e.getMessage());
        }

        return usuarioSalvo;
    }
    @Transactional
    public Usuario cadastrarDonoDeClinicaCompleto(CadastroCompletoRequest dados) throws MessagingException {
        // 1. Validação (Valida o CRMV do Dono)
        var requestValidacao = new ValidacaoClient.CrmvRequest(dados.crmv(), dados.uf(), 0);
        ResponseEntity<String> responseValidacao;

        try {
            responseValidacao = validacaoClient.validarCrmv(requestValidacao);
            System.out.println(responseValidacao);

        } catch (Exception e) {
            // Se a chamada falhar (ex: ms-validacao fora do ar), lança um erro.
            throw new RuntimeException("Falha na comunicação com o serviço de validação: " + e.getMessage());
        }

        // 2. CRIAÇÃO DO USUÁRIO (Transação local)
        Usuario usuarioSalvo = criarUsuario(dados.login(), dados.password(), dados.role());


        var requestPerfil = new ClinicaClient.VeterinarioProfileRequest(
                dados.nomeClinica(),      // Usa o nome oficial validado
                dados.crmv(),      // Usa o CRMV validado
                dados.uf(),        // Usa a UF validada
                usuarioSalvo.getId(),
                dados.nomeVeterinario(),
                dados.cnpj(),
                dados.endereco()
        );


        try {

            clinicaClient.criarPerfilVeterinario(requestPerfil);

        } catch (Exception e) {
            // Se a criação da Clínica falhar, o @Transactional garante o ROLLBACK do Usuário criado.
            throw new RuntimeException("Falha crítica ao cadastrar Clínica/Perfil. Causa: " + e.getMessage());
        }



        return usuarioSalvo;
    }

    // Adicione este método auxiliar PRIVADO no seu UsuarioService.java

    private Usuario criarUsuario(String login, String password, UserRole role) throws MessagingException {
        if (userRepository.findByLogin(login) != null) {
            throw new IllegalArgumentException("Email já cadastrado.");
        }

        String  encryptedPassword = new BCryptPasswordEncoder().encode(password);
        Usuario novoUsuario = new Usuario(login, encryptedPassword, role);
        Usuario usuarioSalvo = userRepository.save(novoUsuario);

        // (Opcional: chamar o sendVerificationEmail aqui se quiser)

        emailService.sendVerificationEmail(usuarioSalvo);

        return usuarioSalvo;
    }

//    public PerfilCompletoResponse montarPerfilCompleto(UUID usuarioId) {
//
//        // 1. Pega o Email do usuário (do próprio MS-Auth)
//        Usuario usuario = userRepository.findById(usuarioId)
//                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
//
//        // 2. Pega os dados complementares da Clínica/Veterinário (via Feign Client)
//        ClinicaClient.VeterinarioProfileResponse dadosClinica = clinicaClient.buscarPerfilVeterinario(usuarioId);
//
//        // 3. Consolida e formata a resposta
//        String crmvCompleto = String.format("CRMV-%s %s", dadosClinica.uf(), dadosClinica.crmv());
//
//        return new PerfilCompletoResponse(
//                dadosClinica.nomeVeterinario(),
//                usuario.getLogin(), // O email
//                crmvCompleto,
//                dadosClinica.nomeClinica()
//        );
//    }


}








