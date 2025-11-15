package br.com.petfy.ms_clinica.repository;

import br.com.petfy.ms_clinica.model.Agenda;
import br.com.petfy.ms_clinica.model.Status;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface AgendaRepository extends JpaRepository<Agenda, UUID> {

    List <Agenda> findByVeterinarioIdAndStatusAndDataHoraInicioAfterOrderByDataHoraInicioAsc(
            UUID veterinarioId,
            Status status,
            LocalDateTime dataAtual
    );


    List<Agenda> findByVeterinarioIdAndStatusAndDataHoraInicioBetweenOrderByDataHoraInicioAsc(
            UUID veterinarioId,
            Status status,
            LocalDateTime dataInicio, // Início do dia (ex: 00:00:00)
            LocalDateTime dataFim     // Fim do dia (ex: 23:59:59)
    );

}
