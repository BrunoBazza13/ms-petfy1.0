package br.com.petfy.ms_procimento.repository;

import br.com.petfy.ms_procimento.model.GuiaVacina;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface GuiaVacinaRepository extends JpaRepository<GuiaVacina, UUID> {

    @Query("SELECT g FROM GuiaVacina g " +
            "JOIN FETCH g.prontuario p " +
            "JOIN FETCH g.vacina v " +
            "WHERE p.petId = :petId")
    List<GuiaVacina> buscarVacinasPorPet(@Param("petId") UUID petId);

}
