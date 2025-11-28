package br.com.petfy.api_gateway.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

public class TutorController {

    private final WebClient.Builder webClient;

    public TutorController(WebClient.Builder webClient) {
        this.webClient = webClient;
    }

    @GetMapping("/{tutorId}")
    public Mono<Map<String, Object>> getTutorInfo(@PathVariable Long tutorId) {

        Mono<Map> tutor = webClient.build()
                .get()
                .uri("http://ms-pet/tutores/" + tutorId)
                .retrieve()
                .bodyToMono(Map.class);

        Mono<Map> auth = webClient.build()
                .get()
                .uri("http://ms-auth/logins/" + tutorId)
                .retrieve()
                .bodyToMono(Map.class);

        return Mono.zip(tutor, auth)
                .map(tuple -> {
                    Map<String, Object> result = new HashMap<>();
                    result.put("nome", tuple.getT1().get("nome"));
                    result.put("login", tuple.getT2().get("login"));
                    return result;
                });
    }
}
