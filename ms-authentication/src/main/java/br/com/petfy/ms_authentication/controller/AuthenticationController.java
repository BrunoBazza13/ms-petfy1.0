package br.com.petfy.ms_authentication.controller;


import br.com.petfy.ms_authentication.dto.*;
import br.com.petfy.ms_authentication.infra.security.TokenService;
import br.com.petfy.ms_authentication.model.Usuario;
import br.com.petfy.ms_authentication.service.EmailService;
import br.com.petfy.ms_authentication.service.UsuarioService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.web.csrf.InvalidCsrfTokenException;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.thymeleaf.util.StringUtils;


@Controller
@RequestMapping("/auth")
public class AuthenticationController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private EmailService emailService;

    /*RF 02: O sistema deve validar que a senha tenha pelo menos 8 caracteres,
    contendo letra maiúscula, minúscula, número e caractere especialx

    RF 03: O sistema deve permitir que o tutor faça login com e-mail e senha.

    RF 26: O sistema deve permitir o controle de acesso individualizado para cada veterinário da clínica

    */
    @ResponseBody
    @PostMapping("/login")
    public ResponseEntity login(@RequestBody @Valid AuthenticationDTO data) {

        var userNamePassword = new UsernamePasswordAuthenticationToken(data.login(), data.password());
        var auth = this.authenticationManager.authenticate(userNamePassword);

        var token = tokenService.genereteToken((Usuario) auth.getPrincipal());

        return ResponseEntity.ok(new LoginResponseDTO(token));
    }

    @GetMapping("/register/verify")
    public String verifyUser(@RequestParam(required = false) String token, final RedirectAttributes redirectAttributes) {

        if (StringUtils.isEmpty(token)) {
            redirectAttributes.addFlashAttribute("error", "Token inválido ou ausente.");
            return "redirect:/login"; // Redireciona para o login SE houver erro
        }

        try {
            emailService.verifyUser(token); // (Certifique-se que este método existe no seu service)

            return "registrationSuccessful";

        } catch (InvalidCsrfTokenException e) { // <-- CORREÇÃO: Capture a exceção correta
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/login"; // Redireciona para o login SE o token for inválido
        }
    }

    @ResponseBody
    @PostMapping("/cadastro/veterinario")
    //@CircuitBreaker(name = "", fallbackMethod = "erroAoCadastrarVeterinario")
    public ResponseEntity<String> cadastrarVeterinario(@RequestBody @Valid CadastroCompletoRequest dadosVeterinario) throws Exception {
       // usuarioService.cadastrarVeterinario(dadosVeterinario);
        usuarioService.cadastrarDonoDeClinicaCompleto(dadosVeterinario);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @ResponseBody
    @PostMapping("/cadastro/tutor")
    @CircuitBreaker(name = "cadastraTutor", fallbackMethod = "erroAoCadastrarTutor")
    public ResponseEntity<String> cadastrarVeterinario(@RequestBody @Valid TutorCadastroRequest dadosTutor) throws Exception {
        usuarioService.cadastrarTutor(dadosTutor, false);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }



    public ResponseEntity<String> erroAoCadastrarTutor(@RequestBody @Valid TutorCadastroRequest dadosTutor, Exception e) throws Exception {
        usuarioService.cadastrarTutor(dadosTutor, true);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }



}
