package br.com.petfy.ms_procimento.controller;

import br.com.petfy.ms_procimento.dto.VacinaResponseDto;
import br.com.petfy.ms_procimento.model.Guia;
import br.com.petfy.ms_procimento.repository.GuiaRepository;
import br.com.petfy.ms_procimento.service.GuiaService;
import br.com.petfy.ms_procimento.service.VacinaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/guias")
public class GuiaController {

    @Autowired
    private GuiaService guiaService;

    @Autowired
    private GuiaRepository guiaRepository;

    @Autowired
    private VacinaService vacinaService;

    @PutMapping("/agendar")
    public ResponseEntity<Void> marcarGuiasComoAgendadas(@RequestParam List<UUID> guiaIds) {
        guiaService.marcarProcedimentos(guiaIds);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/tipo/{guiaId}")
    public ResponseEntity<String> getTipoGuia(@PathVariable UUID guiaId) {
        // 1. Busca a guia no repositório (GuiaRepository)
        Guia guia = guiaRepository.findById(guiaId)
                .orElseThrow(() -> new RuntimeException("Guia não encontrada."));

        // 2. Retorna o tipo de guia (usando o método abstrato que criamos)
        return ResponseEntity.ok(guia.getTipo());
    }

    @GetMapping("/pet/{petId}")
    public ResponseEntity<List<VacinaResponseDto>> listarVacinasPorPet(@PathVariable UUID petId) {

        // Chama o serviço que criámos (que busca na Guia e no Feign Client)
        var lista = vacinaService.listarVacinasDoPet(petId);

        return ResponseEntity.ok(lista);
    }


}
