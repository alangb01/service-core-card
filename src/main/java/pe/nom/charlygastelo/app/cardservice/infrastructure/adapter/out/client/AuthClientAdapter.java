package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.client;


import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.client.dto.ValidateRequest;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.client.dto.ValidateResponse;
import pe.nom.charlygastelo.app.cardservice.domain.exception.InvalidTokenException;
import reactor.core.publisher.Mono;

@Component
@Slf4j
public class AuthClientAdapter {

    private final WebClient webClient;

    public AuthClientAdapter(WebClient.Builder builder,
                             @Value("${client.auth-service.base-url}") String baseUrl) {
        this.webClient = builder.baseUrl(baseUrl).build();
    }

    public Mono<ValidateResponse> validate(String token) {
        return webClient.post()
                .uri("/api/auth/validate")
                .bodyValue(new ValidateRequest(token))
                .retrieve()
                .bodyToMono(ValidateResponse.class)
                .onErrorResume(WebClientResponseException.Unauthorized.class, ex ->{
                    log.info("error {}",ex.getMessage());
                    if (ex.getStatusCode() == HttpStatus.UNAUTHORIZED) {
                        return Mono.error(new InvalidTokenException("Token expirado"));
                    }
                    return Mono.error(new RuntimeException("Error llamando a auth-service"));
                });
    }
}