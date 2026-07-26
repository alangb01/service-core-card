package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.client;


import io.reactivex.rxjava3.core.Single;
import lombok.extern.slf4j.Slf4j;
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
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.client.dto.AccountResponse;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.client.exception.AccountServiceUnavailableException;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.client.mapper.AccountClientMapper;

@Component
@Slf4j
public class AccountClientAdapter implements AccountClientPort {
    private final WebClient webClient;
    private final AccountClientMapper mapper;

    public AccountClientAdapter(WebClient.Builder builder,
                                @Value("${client.account-service.base-url}") String baseUrl,
                                AccountClientMapper mapper) {
        this.webClient = builder.baseUrl(baseUrl).build();
        this.mapper = mapper;
    }

    @CircuitBreaker(name = "account-service", fallbackMethod = "fallbackAccount")
    @TimeLimiter(name = "account-service")
    @Retry(name = "account-service")
    @Override
    public Single<Account> getAccountById(String accountId, String token) {
        log.debug("[AccountClient] getAccountById: accountId {} token {} ",accountId, token);
        return Single.fromPublisher(
                        webClient.get()
                                .uri("/accounts/{id}", accountId)
                                .header(HttpHeaders.AUTHORIZATION, token)
                                .retrieve()
                                .bodyToMono(AccountResponse.class)
                )

                // 1. Convertir 404 → AccountNotFoundException
                .onErrorResumeNext(e -> {
                    if (e instanceof WebClientResponseException.NotFound) {
                        return Single.error(new AccountNotFoundException(
                                "Account no encontrado: " + accountId
                        ));
                    }
                    return Single.error(e);
                })

                // 2. Servicio caído → AccountServiceUnavailableException
                .onErrorResumeNext(e -> {
                    if (e instanceof WebClientRequestException) {
                        return Single.error(new AccountServiceUnavailableException(
                                "Account service no disponible"
                        ));
                    }
                    return Single.error(e);
                })
                .map(mapper::toAccountDomain);
    }

    private Maybe<Account> fallbackAccount(Throwable throwable) {
        return Maybe.error(new AccountServiceUnavailableException("Account service no disponible"));
    }
}
