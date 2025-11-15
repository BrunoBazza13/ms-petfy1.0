package br.com.petfy.ms_clinica.controller;

import br.com.petfy.ms_clinica.dto.agenda.AgendaDetalhadaDto;
import br.com.petfy.ms_clinica.dto.agenda.AgendaRequestDTO;
import br.com.petfy.ms_clinica.dto.agenda.AgendaResponseDTO;
import br.com.petfy.ms_clinica.service.AgendaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/agendas")
public class AgendaController {

    @Autowired
    private AgendaService agendaService;


    @PostMapping("/horarios")
    public ResponseEntity<String> gerarHorarios(@RequestBody @Valid AgendaRequestDTO request) {
        agendaService.gerarHorarios(request);
        return ResponseEntity.ok("Agenda gerada com sucesso!");
    }

    @PutMapping("/{id}/agendar")
    public ResponseEntity<Void> agendarHorario(@PathVariable UUID id) {
        agendaService.ocuparHorario(id);
        return ResponseEntity.ok().build(); // Retorna 200 OK sem corpo
    }

    @GetMapping("/disponibilidade/{veterinario}")
    public ResponseEntity<List<AgendaResponseDTO>> listarHorariosVagos(@PathVariable("veterinario") UUID veterinario,
                                                                       @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        List<AgendaResponseDTO> horarios = agendaService.buscarHorariosDisponiveis(veterinario, data);
        return ResponseEntity.ok(horarios);
    }

    @GetMapping("/agenda/by-ids") //mudar controller para agenda
    public ResponseEntity<List<AgendaDetalhadaDto>> findByIds(@RequestParam List<UUID> ids) {
        List<AgendaDetalhadaDto> agendas = agendaService.listarAgendamentosComDetalhes(ids);
        return ResponseEntity.ok(agendas);
    }



}
