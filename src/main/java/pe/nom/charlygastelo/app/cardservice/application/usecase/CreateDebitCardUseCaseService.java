package pe.nom.charlygastelo.app.cardservice.application.usecase;

import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pe.nom.charlygastelo.app.cardservice.application.usecase.command.CreateDebitCardCommand;
import pe.nom.charlygastelo.app.cardservice.application.usecase.usecase.CreateDebitCardUseCase;
import pe.nom.charlygastelo.app.cardservice.domain.exception.BusinessException;
import pe.nom.charlygastelo.app.cardservice.domain.model.*;
import pe.nom.charlygastelo.app.cardservice.domain.port.cache.DebitCardCachePort;
import pe.nom.charlygastelo.app.cardservice.domain.port.client.AccountClientPort;
import pe.nom.charlygastelo.app.cardservice.domain.port.client.CustomerClientPort;
import pe.nom.charlygastelo.app.cardservice.domain.port.repository.DebitCardRepositoryPort;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.event.CardEventProducer;

import java.time.Instant;

@Service
@Slf4j
@RequiredArgsConstructor
public class CreateDebitCardUseCaseService implements CreateDebitCardUseCase {
    private final CustomerClientPort customerClient;
    private final AccountClientPort accountClient;
    private final DebitCardRepositoryPort repository;
    private final DebitCardCachePort redisCatalog;
    private final CardEventProducer eventProducer;

    public Single<DebitCard> execute(DebitCard request, String token) {

        log.info("[CreateDebitCardUseCase] Starting debit card creation. customerId={}, accountId={}",
                request.getCustomerId(), request.getAccountId());

        return validateCustomerExists(request.getCustomerId(), token)
                .flatMap(customer -> validateAccountExists(request.getAccountId(), token))
                .flatMap(account -> validateAccountType(account))
                .flatMap(ignore -> generateCard(request))
                .flatMap(repository::save)
                .flatMap(saved -> publishEvent(saved).map(x -> saved))
                .doOnSuccess(card ->
                        log.info("[CreateDebitCardUseCase] Debit card created successfully. cardId={}, accountId={}",
                                card.getId(), card.getAccountId()))
                .doOnError(error ->
                        log.error("[CreateDebitCardUseCase] Error creating debit card. accountId={}, reason={}",
                                request.getAccountId(), error.getMessage(), error));
    }

    private Single<Customer> validateCustomerExists(String customerId, String token) {
        return customerClient.getCustomerById(customerId, token)
                .doOnSuccess(c -> log.debug("[CreateDebitCardUseCase] Customer exists. id={}", customerId));
    }

    private Single<Account> validateAccountExists(String accountId, String token) {
        return accountClient.getAccountById(accountId, token)
                .flatMap(account -> {
                    System.out.println("status "+account.getStatus());
                    if (!"ACTIVE".equals(account.getStatus())) {
                        return Single.error(new BusinessException("Account is not active"));
                    }
                    return Single.just(account);
                })
                .doOnSuccess(a -> log.debug("[CreateDebitCardUseCase] Account exists and active. id={}", accountId));
    }

    private Single<Boolean> validateAccountType(Account account) {

        if (account.getType().equals(AccountType.FIXED_TERM)) {
            return Single.error(new BusinessException("Fixed term accounts cannot have debit cards"));
        }

        return Single.just(true);
    }

    private Single<DebitCard> generateCard(DebitCard request) {
        DebitCard card = DebitCard.create(
                request.getCustomerId(),
                request.getAccountId(),
                request.getCurrency(),
                CardNumberGenerator.generateCardNumber(),
                CardNumberGenerator.generateCvv(),
                request.getType()
        );
        return Single.just(card);
    }

    private Single<DebitCard> publishEvent(DebitCard card) {
        return eventProducer.publishDebitCardCreated(card).andThen(Single.just(card));
    }
}
