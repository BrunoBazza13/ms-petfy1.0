package br.com.petfy.ms_agendamento.clint;

import br.com.petfy.ms_agendamento.dto.GuiaResumoDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.UUID;

@FeignClient(name = "MS-PROCIMENTO")
public interface ProcedimentoClient {

    @PutMapping("/guias/agendar")
    ResponseEntity<String> marcarGuiasComoAgendadas(@RequestParam List<UUID> guiaIds);

    @GetMapping("/guias/tipo/{guiaId}")
    ResponseEntity<String> getTipoGuia(@PathVariable UUID guiaId);

    @GetMapping("/prontuario/agendamento/{agendamentoId}/guias-resumo")
    ResponseEntity<List<GuiaResumoDto>> getGuiasResumoByAgendamentoId(@PathVariable UUID agendamentoId);

}
