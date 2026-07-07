package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.clients;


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
import pe.nom.charlygastelo.app.cardservice.domain.exception.AccountNotFoundException;
import pe.nom.charlygastelo.app.cardservice.domain.model.Account;
import pe.nom.charlygastelo.app.cardservice.domain.port.client.AccountClientPort;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.clients.dto.AccountResponse;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.clients.exception.AccountServiceUnavailableException;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.clients.mapper.AccountClientMapper;

@Component
public class AccountClientAdapter implements AccountClientPort {
    private final WebClient webClient;
    private final AccountClientMapper mapper;

    public AccountClientAdapter(WebClient.Builder builder,
                                @Value("${client.account-service.base-url}") String baseUrl,
                                AccountClientMapper mapper) {
        this.webClient = builder.baseUrl(baseUrl).build();
        this.mapper = mapper;
    }

    @CircuitBreaker(name = "accountservice", fallbackMethod = "fallbackAccount")
    @TimeLimiter(name = "accountservice")
    @Retry(name = "accountservice")
    @Override
    public Maybe<Account> getById(String customerId, String token) {

        return Maybe.fromPublisher(
                        webClient.get()
                                .uri("/accounts/{id}", customerId)
                                .header(HttpHeaders.AUTHORIZATION, token)
                                .retrieve()
                                .bodyToMono(AccountResponse.class)
                )

                // 1. Convertir 404 → AccountNotFoundException
                .onErrorResumeNext(e -> {
                    if (e instanceof WebClientResponseException.NotFound) {
                        return Maybe.error(new AccountNotFoundException(
                                "Account no encontrado: " + customerId
                        ));
                    }
                    return Maybe.error(e);
                })

                // 2. Servicio caído → AccountServiceUnavailableException
                .onErrorResumeNext(e -> {
                    if (e instanceof WebClientRequestException) {
                        return Maybe.error(new AccountServiceUnavailableException(
                                "Account service no disponible"
                        ));
                    }
                    return Maybe.error(e);
                })
                .map(mapper::toAccountDomain);
    }

    private Maybe<Account> fallbackAccount(Throwable throwable) {
        return Maybe.error(new AccountServiceUnavailableException("Account service no disponible"));
    }
}
