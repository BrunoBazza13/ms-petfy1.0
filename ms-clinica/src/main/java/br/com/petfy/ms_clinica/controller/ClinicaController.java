package br.com.petfy.ms_clinica.controller;

import br.com.petfy.ms_clinica.dto.agenda.AgendaDetalhadaDto;
import br.com.petfy.ms_clinica.dto.agenda.AgendaRequestDTO;
import br.com.petfy.ms_clinica.dto.agenda.AgendaResponseDTO;
import br.com.petfy.ms_clinica.dto.cadastrocompleto.ClinicaProfileRequest;
import br.com.petfy.ms_clinica.dto.clinica.*;
import br.com.petfy.ms_clinica.dto.perfilveterinario.PerfilCompletoResponse;
import br.com.petfy.ms_clinica.dto.veterinatiodto.VeterinarioCadastroRequest;
import br.com.petfy.ms_clinica.repository.VeterinarioRepository;
import br.com.petfy.ms_clinica.service.AgendaService;
import br.com.petfy.ms_clinica.service.CadastroCompleto;
import br.com.petfy.ms_clinica.service.ClinicaService;
import br.com.petfy.ms_clinica.service.VeterinarioService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/clinica")
public class ClinicaController {

    @Autowired
    private ClinicaService  clinicaService;

    @Autowired
    private AgendaService agendaService;

    @Autowired
    private VeterinarioRepository veterinarioRepository;

    @Autowired
    private VeterinarioService veterinarioService;

    @Autowired
    private CadastroCompleto cadastroCompleto;

    @PostMapping("/cnpj")
    public ResponseEntity<?> cadastraClinica(@RequestBody @Valid ClinicaResquestDTO resquest,
                                             @RequestHeader("X-User-ID") String usuarioIdStr) throws IOException {
        UUID usuarioId = UUID.fromString(usuarioIdStr);

        ClinicaVerificadaDTO resultadoJson = clinicaService.cadastrarClinica(resquest,  usuarioId);

        return ResponseEntity.ok(resultadoJson);

    }

    @PostMapping("/veterinarios") // jogar para veterinariocontrooler
    public ResponseEntity<Void> criarPerfilVeterinario(@RequestBody ClinicaProfileRequest dados) throws IOException {
        cadastroCompleto.criarClinicaCompleta(dados);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/minha-clinica")
    public ResponseEntity<List<ClinicaVerificadaDTO>> buscarMinhaClinica(
            @RequestHeader("X-User-ID") String usuarioIdStr
    ) {
        UUID usuarioId = UUID.fromString(usuarioIdStr);

        // Chama o método que retorna apenas UMA clínica
        List<ClinicaVerificadaDTO> clinicaDto = clinicaService.buscarClinicaDoVeterinarioLogado(usuarioId);

        return ResponseEntity.ok(clinicaDto);
    }

//    @GetMapping
//    public ResponseEntity<PerfilCompletoResponse> buscarPerfil(
//            // Assume-se que você tem algum mecanismo de segurança para pegar o ID do usuário logado
//            // Aqui usamos um header fictício para exemplificar a necessidade do ID.
//            @RequestHeader("X-User-ID") UUID usuarioId) {
//
//        PerfilCompletoResponse perfil = perfilService.montarPerfilCompleto(usuarioId);
//        return ResponseEntity.ok(perfil);
//    }



    @GetMapping("/by-ids")
    public ResponseEntity<List<ClinicaNomeDto>> findByClinicaIds(@RequestParam List<UUID> ids) {
        List<ClinicaNomeDto> agendas = clinicaService.listarClinicas(ids);
        return ResponseEntity.ok(agendas);
    }

    @GetMapping("/{id}")
    public ClinicaNomeDto buscarPorId(@PathVariable("id") UUID id) {
        return clinicaService.bucarClinicaPorId(id);
    }

}
