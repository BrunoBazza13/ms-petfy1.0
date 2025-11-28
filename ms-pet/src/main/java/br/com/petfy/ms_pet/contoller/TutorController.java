package br.com.petfy.ms_pet.contoller;

import br.com.petfy.ms_pet.dto.DadosTutorLogin;
import br.com.petfy.ms_pet.repository.TutorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/tutor")
public class TutorController {


    @Autowired
    private TutorRepository tutorRepository;


}
