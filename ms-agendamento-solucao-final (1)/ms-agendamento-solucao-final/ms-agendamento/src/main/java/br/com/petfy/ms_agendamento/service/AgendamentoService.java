package br.com.petfy.ms_agendamento.service;

import br.com.petfy.ms_agendamento.clint.ClinicaClint;
import br.com.petfy.ms_agendamento.clint.PetClint;
import br.com.petfy.ms_agendamento.clint.ProcedimentoClient;
import br.com.petfy.ms_agendamento.dto.*;
import br.com.petfy.ms_agendamento.model.Agendamento;
import br.com.petfy.ms_agendamento.model.StatusAgendamento;
import br.com.petfy.ms_agendamento.model.TipoAgendamento;
import br.com.petfy.ms_agendamento.repository.AgendamentoRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AgendamentoService {

    @Autowired
    private AgendamentoRepository agendamentoRepository;
    @Autowired
    private PetClint petClient;
    @Autowired
    private ClinicaClint clinicaClient;
    @Autowired
    private ProcedimentoClient procedimentoClient;


    @Transactional
    public AgendamentoResponseDto criarAgendamento(AgendamentoResquestDto agendamentoResquestDto, UUID tutorId) {

        try {
            clinicaClient.agendarHorario(agendamentoResquestDto.agendaId());
        } catch (Exception e) {
            throw new RuntimeException("Não foi possível agendar o horário. Causa: " + e.getMessage());
        }

        Agendamento novoAgendamento = new Agendamento();
        novoAgendamento.setAgendaId(agendamentoResquestDto.agendaId());
        novoAgendamento.setPetId(agendamentoResquestDto.petId());
        novoAgendamento.setVeterinarioId(agendamentoResquestDto.veterinarioId());
        novoAgendamento.setClinicaId(agendamentoResquestDto.clinicaId());
        novoAgendamento.setMotivo(agendamentoResquestDto.motivo());
        novoAgendamento.setTutorId(tutorId); // mudar para pergar o id do tutor e nao usuario
        novoAgendamento.setStatus(StatusAgendamento.CONFIRMADO);

        if (agendamentoResquestDto.guiaIds() != null && !agendamentoResquestDto.guiaIds().isEmpty()) {

            UUID primeiroGuiaId = agendamentoResquestDto.guiaIds().get(0);

            try {
                ResponseEntity<String> response = procedimentoClient.getTipoGuia(primeiroGuiaId);
                String tipoGuiaStr = response.getBody();

                if (tipoGuiaStr != null) {
                    novoAgendamento.setTipoAgendamento(TipoAgendamento.valueOf(tipoGuiaStr.toUpperCase()));
                } else {
                    throw new IllegalArgumentException("Tipo de guia não retornado pelo ms-procedimentos.");
                }

            } catch (Exception e) {
                throw new RuntimeException("Falha ao consultar o tipo de guia no ms-procedimentos. Causa: " + e.getMessage());
            }
        } else {
            novoAgendamento.setTipoAgendamento(TipoAgendamento.CONSULTA);
        }

        Agendamento agendamentoSalvo = agendamentoRepository.save(novoAgendamento);

        if (agendamentoResquestDto.guiaIds() != null && !agendamentoResquestDto.guiaIds().isEmpty()) {
            try {
                procedimentoClient.marcarGuiasComoAgendadas(agendamentoResquestDto.guiaIds());
            } catch (Exception e) {
                throw new RuntimeException("Não foi possível atualizar o status das guias: " + e.getMessage());
            }
        }

        return new AgendamentoResponseDto(agendamentoSalvo);
    }


    public List<AgendamentoDetalhadoDto> listaAgendamentos(UUID tutorId) {
        List<Agendamento> agendamentos = agendamentoRepository.findByTutorId(tutorId);

        if (agendamentos.isEmpty()) {
            return Collections.emptyList();
        }

        List<UUID> petIds = agendamentos.stream()
                .map(Agendamento::getPetId)
                .distinct()
                .toList();

        List<PetClint.PetDTO> petsEncontrados = petClient.findPetsByIds(petIds);

        Map<UUID, PetClint.PetDTO> petsMap = petsEncontrados.stream()
                .collect(Collectors.toMap(PetClint.PetDTO::id, pet -> pet));

        List<UUID> agendaIds = agendamentos.stream().map(Agendamento::getAgendaId).distinct().toList();

        Map<UUID, ClinicaClint.AgendaDetalhadaDTO> agendasMap = clinicaClient.findAgendasByIds(agendaIds).stream()
                .collect(Collectors.toMap(ClinicaClint.AgendaDetalhadaDTO::id, agenda -> agenda));

        return agendamentos.stream().map(agendamento -> {
            PetClint.PetDTO pet = petsMap.get(agendamento.getPetId());
            ClinicaClint.AgendaDetalhadaDTO agendaDetalhada = agendasMap.get(agendamento.getAgendaId());

            if (agendaDetalhada == null) {
                return new AgendamentoDetalhadoDto(agendamento.getId(), agendamento.getStatus(), null, agendamento.getTipoAgendamento(),
                        pet != null ? pet.nome() : "Pet Removido", "Detalhes Indisponíveis", "Clínica Indisponível");
            }

            return new AgendamentoDetalhadoDto(
                    agendamento.getId(),
                    agendamento.getStatus(),
                    agendaDetalhada.dataHoraInicio(),
                    agendamento.getTipoAgendamento(),
                    pet != null ? pet.nome() : "Pet Removido",
                    agendaDetalhada.veterinario() != null ? agendaDetalhada.veterinario().nome() : "Veterinário Indisponível",

                    agendaDetalhada.clinica() != null ? agendaDetalhada.clinica().nome() : "Clínica Indisponível"
            );
        }).collect(Collectors.toList());
    }



    public List<AgendamentoVetDto> listarAgendamentosPorVeterinario(UUID veterinarioId) {

        UUID idDoVeterinario;

        try {
          ClinicaClint.VeterinarioPerfilDTO veterinarioPerfilDTO = clinicaClient.buscarPerfilVeterinarioPorUsuarioId(veterinarioId).getBody();

            if (veterinarioPerfilDTO == null) {
                throw new RuntimeException("O serviço retornou vazio.");
            }

            // 2. Extrai o ID do Veterinário de dentro do DTO
            idDoVeterinario = veterinarioPerfilDTO.id();
        } catch (Exception e) {
            throw new RuntimeException("Não foi possível encontrar o id: " + e.getMessage());
        }


        // 1. Busca os agendamentos desse vet no banco local
        List<Agendamento> agendamentos = agendamentoRepository.findByVeterinarioId(idDoVeterinario);

        if (agendamentos.isEmpty()) {
            return Collections.emptyList();
        }

        // 2. Coleta os IDs para buscar informações externas (Pet e Agenda)
        List<UUID> petIds = agendamentos.stream()
                .map(Agendamento::getPetId)
                .distinct()
                .toList();

        List<UUID> agendaIds = agendamentos.stream()
                .map(Agendamento::getAgendaId)
                .distinct()
                .toList();

        // 3. Busca os dados nos outros microsserviços e cria Mapas para acesso rápido
        // Mapa de Pets (ID -> Objeto Pet)
        Map<UUID, PetClint.PetDTO> petsMap = petClient.findPetsByIds(petIds).stream()
                .collect(Collectors.toMap(PetClint.PetDTO::id, pet -> pet));

        // Mapa de Agendas (ID -> Objeto Agenda)
        Map<UUID, ClinicaClint.AgendaDetalhadaDTO> agendasMap = clinicaClient.findAgendasByIds(agendaIds).stream()
                .collect(Collectors.toMap(ClinicaClint.AgendaDetalhadaDTO::id, agenda -> agenda));

        // 4. Monta a lista de retorno expandindo cada guia em uma linha separada
        List<AgendamentoVetDto> resultado = new ArrayList<>();
        
        for (Agendamento agendamento : agendamentos) {
            // Pega os dados dos mapas
            PetClint.PetDTO pet = petsMap.get(agendamento.getPetId());
            ClinicaClint.AgendaDetalhadaDTO agenda = agendasMap.get(agendamento.getAgendaId());

            // Validações simples para não quebrar se o pet/agenda tiver sido deletado
            String nomePet = (pet != null) ? pet.nome() : "Pet não encontrado";
            UUID idPet = (pet != null) ? pet.id() : null;
            LocalDateTime dataHora = (agenda != null) ? agenda.dataHoraInicio() : null;

            TipoAgendamento tipo = agendamento.getTipoAgendamento();
            
            // CONSULTA: adiciona uma linha sem guia
            if (tipo == TipoAgendamento.CONSULTA) {
                resultado.add(new AgendamentoVetDto(
                        agendamento.getId(),
                        idPet,
                        nomePet,
                        "Tutor (Não carregado)",
                        dataHora,
                        agendamento.getStatus(),
                        agendamento.getTipoAgendamento(),
                        null,  // guiaId
                        null   // guiaNome
                ));
            } else {
                // VACINA ou EXAME: busca as guias e cria uma linha para cada
                List<GuiaResumoDto> guias = null;
                
                try {
                    ResponseEntity<List<GuiaResumoDto>> response = procedimentoClient.getGuiasResumoByAgendamentoId(agendamento.getId());
                    if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                        guias = response.getBody();
                    }
                } catch (Exception e) {
                    System.err.println("Erro ao buscar Guias para agendamento " + agendamento.getId() + ": " + e.getMessage());
                }
                
                // Se encontrou guias, cria uma linha para cada guia
                if (guias != null && !guias.isEmpty()) {
                    for (GuiaResumoDto guia : guias) {
                        resultado.add(new AgendamentoVetDto(
                                agendamento.getId(),
                                idPet,
                                nomePet,
                                "Tutor (Não carregado)",
                                dataHora,
                                agendamento.getStatus(),
                                agendamento.getTipoAgendamento(),
                                guia.id(),
                                guia.nome()
                        ));
                    }
                } else {
                    // Se não encontrou guias, adiciona uma linha sem guia
                    resultado.add(new AgendamentoVetDto(
                            agendamento.getId(),
                            idPet,
                            nomePet,
                            "Tutor (Não carregado)",
                            dataHora,
                            agendamento.getStatus(),
                            agendamento.getTipoAgendamento(),
                            null,
                            null
                    ));
                }
            }
        }
        
        return resultado;
    }



    public AgendamentoIdResponseDto buscaAgendamentoPorID(UUID id){

        Agendamento agendamento = agendamentoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("agendamento não encontrada com o ID: " + id));

        System.out.print(agendamento.getPetId());
        return new AgendamentoIdResponseDto(agendamento);

    }

    @Transactional
    public void finalizarAgendamento(UUID agendamentoId) {
        Agendamento agendamento = agendamentoRepository.findById(agendamentoId)
                .orElseThrow(() -> new RuntimeException("Agendamento com ID " + agendamentoId + " não encontrado."));

        // Regra de negócio: Só pode finalizar uma consulta que estava CONFIRMADA.
        if (agendamento.getStatus() != StatusAgendamento.CONFIRMADO) {
            throw new IllegalStateException("Apenas agendamentos confirmados podem ser finalizados.");
        }

        agendamento.setStatus(StatusAgendamento.FINALIZADO);
        agendamentoRepository.save(agendamento);
    }


}
