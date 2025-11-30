package br.com.petfy.api_gateway.infra.security;

import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;
import  java.util.Map;
import static java.util.Map.entry;
import java.util.function.Predicate;

@Component
public class AuthenticationGatewayFilterFactory extends AbstractGatewayFilterFactory<AuthenticationGatewayFilterFactory.Config> {

    public static class Config {
        // pode deixar vazia
    }

    public AuthenticationGatewayFilterFactory() {
        super(Config.class);
    }

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public GatewayFilter apply(AuthenticationGatewayFilterFactory.Config config) {
        return (exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();

            // Rotas públicas que não precisam de token (ex: login, cadastro)
            final List<String> publicEndpoints = List.of("/auth/login", "/usuarios/cadastro");

            Predicate<ServerHttpRequest> isPublic = r -> publicEndpoints.stream()
                    .anyMatch(uri -> r.getURI().getPath().contains(uri));

            if (isPublic.test(request)) {
                return chain.filter(exchange); // Deixa passar requisições para rotas públicas
            }

            // Verifica se o cabeçalho de autorização existe
            if (!request.getHeaders().containsKey(HttpHeaders.AUTHORIZATION)) {
                return onError(exchange, HttpStatus.UNAUTHORIZED);
            }

            // Pega o token do cabeçalho
            String authHeader = request.getHeaders().get(HttpHeaders.AUTHORIZATION).get(0);
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                authHeader = authHeader.substring(7); // Remove o "Bearer "
            }

            // Valida o token
            try {
                // 4️⃣ Valida o token
                jwtUtil.validateToken(authHeader);

                // 5️⃣ Pega claims
                Claims claims = jwtUtil.getClaims(authHeader);
                String userId = claims.getSubject();
                String role = claims.get("role", String.class);// role do usuário

                System.out.println("ROLE DO TOKEN: " + role);

                // 6️⃣ Define quais roles podem acessar cada rota
                Map<String, List<String>> routeRoles = Map.ofEntries(
                        entry("/prontuario/veterinatio", List.of("ADMIN", "VETERINARIO")),
                        entry("/prontuario/pet", List.of("TUTOR", "ADMIN")),
                        entry("/clinica", List.of("ADMIN")),
                        entry("/agendas/disponibilidade", List.of("TUTOR")),
                        entry("/agendas/horarios", List.of("ADMIN")),
                        entry("/racas/por-especie/{especieId}", List.of("TUTOR")),
                        entry("/especies", List.of("TUTOR")),
                        entry("/geocoding", List.of("TUTOR")),
                        entry("/agendamentos", List.of("TUTOR", "ADMIN")),
                        entry("/pets", List.of("TUTOR")),
                        entry("/guias/pet", List.of("TUTOR")) // Agora funciona com 11 ou mais!
                );
                String path = request.getURI().getPath();

                // 7️⃣ Verifica dinamicamente a role
                for (Map.Entry<String, List<String>> entry : routeRoles.entrySet()) {
                    String routePrefix = entry.getKey();
                    List<String> allowedRoles = entry.getValue();

                    if (path.startsWith(routePrefix)) {
                        if (!allowedRoles.contains(role)) {
                            return onError(exchange, HttpStatus.FORBIDDEN); // 403 se role não tiver permissão
                        }
                        break;
                    }
                }

                // 8️⃣ Adiciona informações nos headers para microsserviços
                ServerHttpRequest mutatedRequest = request.mutate()
                        .header("X-User-ID", userId)
                        .header("X-User-Role", role)
                        .build();

                return chain.filter(exchange.mutate().request(mutatedRequest).build());

            } catch (Exception e) {
                return onError(exchange, HttpStatus.UNAUTHORIZED);
            }
        };
    }


    private Mono<Void> onError(ServerWebExchange exchange, HttpStatus httpStatus) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(httpStatus);
        return response.setComplete();
    }

    // Classe de configuração vazia, necessária para o Factor

}
