package pe.nom.charlygastelo.app.cardservice.infrastructure.clients;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import io.reactivex.rxjava3.core.Maybe;
import pe.nom.charlygastelo.app.cardservice.domain.model.Customer;
import pe.nom.charlygastelo.app.cardservice.domain.port.CustomerClientPort;
import pe.nom.charlygastelo.app.cardservice.infrastructure.clients.dto.CustomerResponse;
import pe.nom.charlygastelo.app.cardservice.infrastructure.clients.exception.CustomerServiceUnavailableException;
import pe.nom.charlygastelo.app.cardservice.infrastructure.clients.mapper.CustomerClientMapper;

@Component
public class CustomerClient implements CustomerClientPort {
    private final WebClient webClient;
    private final CustomerClientMapper mapper;

    @Value("${jwt.secret}")
    private String secret;

    public CustomerClient(WebClient.Builder builder,
                         @Value("${client.customer-service.base-url}") String baseUrl,
                          CustomerClientMapper clientMapper) {
        this.webClient = builder.baseUrl(baseUrl).build();
        this.mapper = clientMapper;
    }

    @CircuitBreaker(name = "customerservice", fallbackMethod = "fallbackAccount")
    @TimeLimiter(name = "customerservice")
    @Retry(name = "customerservice")
    @Override
    public Maybe<Customer> getById(String customerId) {

        return Maybe.fromPublisher(
                        webClient.get()
                                .uri("/api/customers/{id}", customerId)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + secret)
                                .retrieve()
                                .bodyToMono(CustomerResponse.class)
                )
                // 1. Convertir 404 → Maybe.empty()
                .onErrorResumeNext(e -> {
                    if (e instanceof WebClientResponseException.NotFound) {
                        return Maybe.empty(); // el recurso no existe
                    }
                    return Maybe.error(e);
                })

                // 2. Servicio caído → CustomerServiceUnavailableException
                .onErrorResumeNext(e -> {
                    if (e instanceof WebClientRequestException) {
                        return Maybe.error(new CustomerServiceUnavailableException(
                                "Customer service no disponible"
                        ));
                    }
                    return Maybe.error(e);
                })

                // 3. Mapear al dominio
                .map(mapper::toDomain);
    }

    private Maybe<Customer> fallbackAccount(String customerId, Throwable throwable) {
        return Maybe.error(new CustomerServiceUnavailableException("Customer service no disponible"));
    }
}
