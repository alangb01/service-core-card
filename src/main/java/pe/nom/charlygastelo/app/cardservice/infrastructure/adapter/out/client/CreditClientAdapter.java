package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.client;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import io.reactivex.rxjava3.core.Single;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import pe.nom.charlygastelo.app.cardservice.domain.exception.CustomerNotFoundException;
import pe.nom.charlygastelo.app.cardservice.domain.exception.ServiceUnavailableException;
import pe.nom.charlygastelo.app.cardservice.domain.model.Credit;
import pe.nom.charlygastelo.app.cardservice.domain.port.client.CreditClientPort;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.client.dto.CreateCreditRequest;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.client.dto.OverdueDebtResponse;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.client.mapper.CreditClientMapper;

@Component
@Slf4j
public class CreditClientAdapter implements CreditClientPort {
    private final WebClient webClient;
    private final CreditClientMapper mapper;

    public CreditClientAdapter(WebClient.Builder builder,
                                @Value("${client.credit-service.base-url}") String baseUrl,
                               CreditClientMapper mapper) {
        this.webClient = builder.baseUrl(baseUrl).build();
        this.mapper = mapper;
    }
    @CircuitBreaker(name = "creditservice", fallbackMethod = "fallbackHasOverdueDebt")
    @TimeLimiter(name = "creditservice")
    @Retry(name = "creditservice")
    @Override
    public Single<Boolean> hasOverdueDebt(String customerId, String token) {
        System.out.println("[CreditClient] hasOverdueDebt: customerId "+customerId);
        return Single.fromPublisher(
                        webClient.get()
                                .uri("/customers/{customerId}/credits/overdue", customerId)
                                .header(HttpHeaders.AUTHORIZATION, token)
                                .retrieve()
                                .bodyToMono(OverdueDebtResponse.class)

                )

                // 1. Convertir 404 → CustomerNotFoundException
                .onErrorResumeNext(e -> {
                    if (e instanceof WebClientResponseException.NotFound) {
                        return Single.error(new CustomerNotFoundException(
                                "Credit not found: " + customerId
                        ));
                    }
                    return Single.error(e);
                })

                // 2. Servicio caído → CustomerServiceUnavailableException
                .onErrorResumeNext(e -> {
                    if (e instanceof WebClientRequestException) {
                        return Single.error(new ServiceUnavailableException(
                                "Credit service no disponible"
                        ));
                    }
                    return Single.error(e);
                })
                .map(OverdueDebtResponse::hasOverdueDebt);
    }

    public Single<Boolean> fallbackHasOverdueDebt(String id, String token) {
        return Single.error(new ServiceUnavailableException("Credit service no disponible"));
    }

    @CircuitBreaker(name = "credit-service", fallbackMethod = "fallbackCreateCredit")
    @TimeLimiter(name = "credit-service")
    @Retry(name = "credit-service")
    @Override
    public Single<Credit> createCredit(CreateCreditRequest request, String token) {

        return Single.fromPublisher(
                        webClient.post()
                                .uri("/credits")
                                .header(HttpHeaders.AUTHORIZATION, token)
                                .bodyValue(request)
                                .retrieve()
                                .bodyToMono(Credit.class)
                )
                .doOnSuccess(credit ->
                        log.info("[CreditClientAdapter] Credit created successfully. creditId={}, productId={}",
                                credit.id(), credit.productId())
                )
                .doOnError(error ->
                        log.error("[CreditClientAdapter] Error creating credit. reason={}", error.getMessage(), error)
                );
    }
    public Single<Boolean> fallbackCreateCredit(String id, String token) {
        return Single.error(new ServiceUnavailableException("Credit service no disponible"));
    }

}
