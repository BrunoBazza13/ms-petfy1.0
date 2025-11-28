package br.com.petfy.ms_procimento.service;

import br.com.petfy.ms_procimento.client.AgendamentoClient;
import br.com.petfy.ms_procimento.client.ClinicaClint;
import br.com.petfy.ms_procimento.client.PetClient;
import br.com.petfy.ms_procimento.dto.*;
import br.com.petfy.ms_procimento.model.*;
import br.com.petfy.ms_procimento.repository.*;
import jakarta.transaction.Status;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ProntuarioService {

    @Autowired
    private ProntuarioRepository prontuarioRepository;

    @Autowired
    private AgendamentoClient agendamentoClient;

    @Autowired
    private PetClient petClient;

    @Autowired
    private VacinasRespository vacinasRespository;

    @Autowired
    private ExamesRespository examesRespository;

    @Autowired
    private ClinicaClint clinicaClient;

    @Autowired
    private GuiaRepository guiaRepository;


    @Transactional
    public ProntuarioResponseDto gerarProntuarioEGuias(ProntuarioRequestDto dto, UUID veterinarioUsuarioId) {

        AgendamentoClient.AgendamentoDTO agendamento;
        try {
            agendamento = agendamentoClient.findAgendamentoById(dto.agendamentoId()).getBody();
        } catch (Exception e) {
            throw new RuntimeException("Agendamento com ID " + dto.agendamentoId() + " não encontrado ou serviço indisponível.");
        }

        System.out.print(agendamento.veterinarioId());

        Prontuario novoProntuario = new Prontuario();

        novoProntuario.setAgendamentoId(agendamento.id());
        novoProntuario.setPetId(agendamento.petId());
        novoProntuario.setVeterinarioId(agendamento.veterinarioId());
        novoProntuario.setClinicaId(agendamento.clinicaId());

        VeterinarioResponseDto veterinario = clinicaClient.buscarVeterinarioPorId(agendamento.veterinarioId());

        novoProntuario.setVeterinarioId(veterinario.id());
        novoProntuario.setSinaisClinicos(dto.sinaisClinicos());
        novoProntuario.setExameFisico(dto.exameFisico());
        novoProntuario.setDiagnostico(dto.diagnostico());
        novoProntuario.setCondutasRealizadas(dto.condutasRealizadas());
        novoProntuario.setEvolucaoClinica(dto.evolucaoClinica());
        novoProntuario.setDataConsulta(LocalDateTime.now());
        novoProntuario.setPrescricao(dto.prescricao());

        List<Guia> guiasGeradas = new ArrayList<>();


        if (dto.guiasConcluidasIds() != null && !dto.guiasConcluidasIds().isEmpty()) {
            List<Guia> guiasConcluidas = guiaRepository.findAllById(dto.guiasConcluidasIds());

            for (Guia guia : guiasConcluidas) {
                if (guia.getStatus() != StatusGuia.AGENDADO) {
                    throw new IllegalStateException("A guia " + guia.getId() + " não estava com status AGENDADO.");
                }

                guia.setStatus(StatusGuia.CONCLUIDO);
                guia.setProntuario(novoProntuario); // vincula essa guia ao novo prontuário
                guiasGeradas.add(guia);
            }
        }



        if (dto.vacinasSolicitadasIds() != null && !dto.vacinasSolicitadasIds().isEmpty()) {
            for (UUID vacinaId : dto.vacinasSolicitadasIds()) {
                // Busca a vacina no catálogo
                Vacinas vacina = vacinasRespository.findById(vacinaId)
                        .orElseThrow(() -> new RuntimeException("Vacina com ID " + vacinaId + " não encontrada no catálogo."));

                // Cria a guia específica para esta vacina
                GuiaVacina guiaVacina = new GuiaVacina();
                guiaVacina.setProntuario(novoProntuario); // Vincula a guia ao prontuário
                guiaVacina.setVacina(vacina);
                guiaVacina.setStatus(StatusGuia.PENDENTE);
                guiasGeradas.add(guiaVacina);
            }
        }

        if (dto.examesSolicitadosIds() != null && !dto.examesSolicitadosIds().isEmpty()) {

            for (UUID exameId : dto.examesSolicitadosIds()) {

                Exames tipoExame = examesRespository.findById(exameId)
                        .orElseThrow(() -> new RuntimeException("Tipo de Exame com ID " + exameId + " não encontrado no catálogo."));

                GuiaExame guiaExame = new GuiaExame();
                guiaExame.setProntuario(novoProntuario);
                guiaExame.setExame(tipoExame);
                guiaExame.setStatus(StatusGuia.PENDENTE);
                guiasGeradas.add(guiaExame);
            }
        }

        novoProntuario.setGuiasGeradas(guiasGeradas);

        PetResponseDto pet = petClient.buscarPetPorId(agendamento.petId()).getBody();
        ClinicaResponseDto clinica = clinicaClient.bucarClinicaPorid(agendamento.clinicaId());


        Prontuario prontuarioSalvo = prontuarioRepository.save(novoProntuario);


        try {
            System.out.println("Enviando requisição PUT para finalizar o agendamento ID: " + prontuarioSalvo.getAgendamentoId());
            agendamentoClient.finalizarAgendamento(prontuarioSalvo.getAgendamentoId());

        } catch (Exception e) {
            // Se a chamada para finalizar falhar, a criação do prontuário é desfeita (rollback)
            throw new RuntimeException("O prontuário foi criado, mas falhou ao tentar finalizar o agendamento. Causa: " + e.getMessage());
        }


        return new ProntuarioResponseDto(prontuarioSalvo, pet, clinica, veterinario);
    }


    public List<ProntuarioResponseDto> buscarProntuario(UUID petId){

        List<Prontuario> prontuarios = prontuarioRepository.findByPetId(petId);

        if (prontuarios.isEmpty()) {
            return Collections.emptyList();
        }

        // --- ETAPA 2: COLETAR IDs PARA AS BUSCAS EXTERNAS ---
        // Extrai os IDs únicos de veterinários e clínicas para evitar chamadas repetidas.
        List<UUID> veterinarioIds = prontuarios.stream().map(Prontuario::getVeterinarioId).distinct().toList();
        List<UUID> clinicaIds = prontuarios.stream().map(Prontuario::getClinicaId).distinct().toList();

        // --- ETAPA 3: ORQUESTRAR AS CHAMADAS EM LOTE ---
        // Faz uma única chamada para cada microserviço para obter todos os dados necessários de uma vez.
        PetResponseDto petInfo = petClient.buscarPetPorId(petId).getBody();

        Map<UUID, VeterinarioResponseDto> veterinariosMap = clinicaClient.findVeterinariosByIds(veterinarioIds).stream()
                .collect(Collectors.toMap(VeterinarioResponseDto::id, vet -> vet));

        Map<UUID, ClinicaResponseDto> clinicasMap = clinicaClient.findClinicasByIds(clinicaIds).stream()
                .collect(Collectors.toMap(ClinicaResponseDto::id, clinica -> clinica));

        // --- ETAPA 4: MONTAR A RESPOSTA FINAL ---
        // Itera sobre os prontuários encontrados e usa os Mapas para juntar as informações rapidamente.
        return prontuarios.stream().map(prontuario -> {
            VeterinarioResponseDto vetInfo = veterinariosMap.get(prontuario.getVeterinarioId());
            ClinicaResponseDto clinicaInfo = clinicasMap.get(prontuario.getClinicaId());


            // Converte as guias da entidade para DTOs
            List<GuiaResponseDto> guiasDto = prontuario.getGuiasGeradas().stream()
                    .map(guia -> new GuiaResponseDto(guia.getId(), guia.getTipo(), guia.getNomeProcedimento(), guia.getStatus()))
                    .toList();

            return new ProntuarioResponseDto(
                    prontuario,
                    petInfo,
                    clinicaInfo,
                    vetInfo
            );
        }).collect(Collectors.toList());
    }

    @Transactional
    public List<ProcedimentoCatalogoDto> buscarCatalogoPorTipoEEspecie(String tipo) {

        List<ProcedimentoCatalogoDto> catalogoFinal = new ArrayList<>();

        String tipoUpper = tipo.toUpperCase();

        if ("VACINA".equals(tipoUpper)) {
            List<Vacinas> vacinas = vacinasRespository.findAll();

            List<ProcedimentoCatalogoDto> vacinasDto = vacinas.stream()
                    .map(v -> new ProcedimentoCatalogoDto(v.getId(), v.getNome()))
                    .collect(Collectors.toList());

            catalogoFinal.addAll(vacinasDto);
        }

        if ("EXAME".equals(tipoUpper)) {
            List<Exames> exames = examesRespository.findAll();

            List<ProcedimentoCatalogoDto> examesDto = exames.stream()
                    .map(te -> new ProcedimentoCatalogoDto(te.getId(), te.getNome()))
                    .collect(Collectors.toList());

            catalogoFinal.addAll(examesDto);
        }

        if (!"VACINA".equals(tipoUpper) && !"EXAME".equals(tipoUpper)) {
            throw new IllegalArgumentException("Tipo de procedimento inválido. Use 'VACINA' ou 'EXAME'.");
        }

        return catalogoFinal;
    }


    /**
     * Busca o ID da primeira guia associada a um agendamento.
     * @param agendamentoId ID do agendamento
     * @return ID da guia ou null se não encontrar
     */
    public UUID getGuiaIdByAgendamentoId(UUID agendamentoId) {
        Optional<Prontuario> prontuarioOptional = prontuarioRepository.findByAgendamentoId(agendamentoId);

        if (prontuarioOptional.isPresent()) {
            Prontuario prontuario = prontuarioOptional.get();
            // Assumindo que o prontuário só terá uma guia concluída (a que gerou o prontuário)
            // ou que a primeira guia gerada é a que interessa.
            // Se houver múltiplas guias, esta lógica pode precisar de refinamento.
            if (!prontuario.getGuiasGeradas().isEmpty()) {
                return prontuario.getGuiasGeradas().get(0).getId();
            }
        }
        return null;
    }


}


