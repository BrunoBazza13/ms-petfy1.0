// ============================================
// IMPLEMENTAÇÃO FINAL PARA O MS-PROCEDIMENTOS
// Retorna lista de GuiaResumoDto (id + nome)
// ============================================

// 1. CRIAR O DTO GuiaResumoDto no ms-procedimentos
// Arquivo: src/main/java/br/com/petfy/ms_procedimentos/dto/GuiaResumoDto.java

package br.com.petfy.ms_procedimentos.dto;

import java.util.UUID;

public record GuiaResumoDto(
        UUID id,
        String tipo,  // "VACINA" ou "EXAME"
        String nome   // Nome da vacina ou do exame
) {
}


// ============================================
// 2. IMPLEMENTAR O MÉTODO NO SERVICE
// ============================================

public List<GuiaResumoDto> getGuiasResumoByAgendamentoId(UUID agendamentoId) {
    // 1. PRIMEIRO: Tenta buscar guias pelo prontuário (agendamento FINALIZADO)
    Optional<Prontuario> prontuarioOptional = prontuarioRepository.findByAgendamentoId(agendamentoId);
    
    if (prontuarioOptional.isPresent()) {
        Prontuario prontuario = prontuarioOptional.get();
        
        if (!prontuario.getGuiasGeradas().isEmpty()) {
            // Mapeia as guias do prontuário
            return prontuario.getGuiasGeradas().stream()
                    .map(guia -> mapearGuiaParaResumo(guia))
                    .collect(Collectors.toList());
        }
    }
    
    // 2. SE NÃO ENCONTROU PRONTUÁRIO: Busca guias com status AGENDADA (agendamento CONFIRMADO)
    List<Guia> guiasAgendadas = guiaRepository.findByAgendamentoIdAndStatus(agendamentoId, StatusGuia.AGENDADA);
    
    if (!guiasAgendadas.isEmpty()) {
        return guiasAgendadas.stream()
                .map(guia -> mapearGuiaParaResumo(guia))
                .collect(Collectors.toList());
    }
    
    // Retorna lista vazia se não encontrou nada
    return Collections.emptyList();
}

// Método auxiliar para mapear Guia para GuiaResumoDto
private GuiaResumoDto mapearGuiaParaResumo(Guia guia) {
    String tipo;
    String nome;
    
    // Verifica se é vacina ou exame
    if (guia.getVacina() != null) {
        tipo = "VACINA";
        nome = guia.getVacina().getNome();
    } else if (guia.getExame() != null) {
        tipo = "EXAME";
        nome = guia.getExame().getNome();
    } else {
        tipo = "DESCONHECIDO";
        nome = "Sem nome";
    }
    
    return new GuiaResumoDto(guia.getId(), tipo, nome);
}


// ============================================
// 3. ADICIONAR MÉTODO NO REPOSITORY (se não existir)
// ============================================

// Interface GuiaRepository
public interface GuiaRepository extends JpaRepository<Guia, UUID> {
    
    // Busca guias por agendamento e status
    List<Guia> findByAgendamentoIdAndStatus(UUID agendamentoId, StatusGuia status);
    
}


// ============================================
// 4. CRIAR O ENDPOINT NO CONTROLLER
// ============================================

@GetMapping("/prontuario/agendamento/{agendamentoId}/guias-resumo")
public ResponseEntity<List<GuiaResumoDto>> getGuiasResumoByAgendamentoId(@PathVariable UUID agendamentoId) {
    List<GuiaResumoDto> guias = prontuarioService.getGuiasResumoByAgendamentoId(agendamentoId);
    return ResponseEntity.ok(guias);
}


// ============================================
// EXEMPLO DE RESPOSTA DA API:
// ============================================

// GET /prontuario/agendamento/{agendamentoId}/guias-resumo

// Resposta (prontuário com 3 guias):
[
    {
        "id": "791716c1-e2ee-41f4-96e3-5ea3b1ccd8ae",
        "tipo": "VACINA",
        "nome": "Vacina Antirrábica"
    },
    {
        "id": "ae8561d2-34bc-450a-ab45-209881139ce3",
        "tipo": "VACINA",
        "nome": "Vacina V10"
    },
    {
        "id": "0f30d348-feb5-4c00-a2d4-83b871ec8e58",
        "tipo": "EXAME",
        "nome": "Exame de Sangue Completo"
    }
]


// ============================================
// OBSERVAÇÃO IMPORTANTE:
// ============================================

// O ms-agendamento vai receber essa lista e criar UMA LINHA para CADA guia.
// Então se o prontuário tem 3 guias, vão aparecer 3 linhas na listagem,
// todas com o mesmo idAgendamento mas com guiaId e guiaNome diferentes.
