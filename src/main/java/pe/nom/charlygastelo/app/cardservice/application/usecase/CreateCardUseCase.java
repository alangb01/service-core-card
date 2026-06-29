package pe.nom.charlygastelo.app.cardservice.application.usecase;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import pe.nom.charlygastelo.app.cardservice.domain.exception.*;
import pe.nom.charlygastelo.app.cardservice.domain.model.*;
import pe.nom.charlygastelo.app.cardservice.domain.port.*;
import pe.nom.charlygastelo.app.cardservice.domain.exception.CardNotAllowedException;

@Slf4j
@RequiredArgsConstructor
public class CreateCardUseCase {

    private final CardRepositoryPort cardRepository;
    private final CardCachePort cache;
    private final AccountEventPort accountEventPort;
    private final CustomerEventPort customerEventPort;
    private final CreditEventPort creditEventPort;
    private final CardProducerPort producer;

    public Single<Card> execute(Card card) {
        log.info("[CARD-CREATE] Starting card creation. cardNumber={}, customerId={}",
                card.cardNumber(), card.customerId());

        return validateCustomer(card.customerId())
                .flatMap(customer ->
                        validateNoOverdueDebt(customer.id())
                                .andThen(validateCardTypeRules(card, customer))
                                .andThen(Single.just(customer))
                )
                .flatMap(customer ->
                        cardRepository.findByCardNumber(card.cardNumber())
                                .isEmpty()
                                .flatMap(isEmpty -> {
                                    if (!isEmpty) {
                                        return Single.error(new CardAlreadyExistsException(
                                                "Card number already exists"
                                        ));
                                    }
                                    return cardRepository.save(card);
                                })
                )
                .flatMap(saved ->
                        updateCache(saved)
                                .andThen(Single.just(saved))
                )
                .flatMap(saved ->
                        producer.publishCardCreated(saved)
                                .doOnComplete(() ->
                                        log.info("[CARD-CREATE] CardCreatedEvent published. cardId={}", saved.id()))
                                .andThen(Single.just(saved))
                )
                .doOnSuccess(saved ->
                        log.info("[CARD-CREATE] Card created successfully. cardId={}", saved.id()))
                .doOnError(e ->
                        log.error("[CARD-CREATE] Error creating card. cardNumber={}, reason={}",
                                card.cardNumber(), e.getMessage(), e));
    }

    private Completable validateNoOverdueDebt(String customerId) {
        return creditEventPort.hasOverdueDebt(customerId)
                .flatMapCompletable(hasDebt -> {
                    if (hasDebt) {
                        return Completable.error(
                                new OverdueDebtException("Customer has overdue debt")
                        );
                    }
                    return Completable.complete();
                });
    }

    private Single<Customer> validateCustomer(String customerId) {
        log.info("[CARD-CREATE] Validating customer {}", customerId);

        return customerEventPort.requestCustomerById(customerId)
                .flatMap(customer -> {
                    if (!customer.active()) {
                        return Single.error(
                                new CustomerInactiveException("Customer is inactive")
                        );
                    }
                    return Single.just(customer);
                });
    }

    private Completable validateCardTypeRules(Card card, Customer customer) {
        if (card.type() == CardType.CREDIT) {
            return validateCreditCardRules(card, customer);
        }

        return validateDebitCardRules(card);
    }

    private Completable validateCreditCardRules(Card card, Customer customer) {
        log.info("[CARD-CREATE] Validating credit card rules. cardId={}", card.id());

        if (card.creditLimit() == null
                || card.creditLimit().compareTo(card.minCreditLimit()) < 0) {
            return Completable.error(
                    new InvalidCreditLimitException("Credit limit is below minimum allowed")
            );
        }

        if (card.creditLimit().compareTo(card.maxCreditLimit()) > 0) {
            return Completable.error(
                    new InvalidCreditLimitException("Credit limit exceeds maximum allowed")
            );
        }

        if (!customer.canHaveCreditCard()) {
            return Completable.error(
                    new CardNotAllowedException("Customer profile does not allow credit cards")
            );
        }

        return Completable.complete();
    }

    private Completable validateDebitCardRules(Card card) {
        log.info("[CARD-CREATE] Validating debit card rules. cardId={}", card.id());

        if (card.accountId() == null || card.accountId().isBlank()) {
            return Completable.error(
                    new AccountNotFoundException("Debit card requires an associated account")
            );
        }

        return accountEventPort.requestAccountById(card.accountId())
                .flatMapCompletable(account -> {
                    if (!account.isActive()) {
                        return Completable.error(
                                new AccountInactiveException("Associated account is inactive")
                        );
                    }

                    if (!account.customerId().equals(card.customerId())) {
                        return Completable.error(
                                new AccountOwnershipException("Account does not belong to card customer")
                        );
                    }

                    return Completable.complete();
                });
    }

    private Completable updateCache(Card card) {
        return safeCacheDelete(card.id())
                .andThen(safeCacheSave(card));
    }

    private Completable safeCacheDelete(String cardId) {
        Completable op = cache.delete(cardId);

        if (op == null) {
            log.warn("[CARD-CREATE] CardCachePort.delete returned null. cardId={}", cardId);
            return Completable.complete();
        }

        return op.onErrorComplete(e -> {
            log.warn("[CARD-CREATE] Cache eviction failed. cardId={}, reason={}",
                    cardId, e.getMessage());
            return true;
        });
    }

    private Completable safeCacheSave(Card card) {
        Completable op = cache.save(card);

        if (op == null) {
            log.warn("[CARD-CREATE] CardCachePort.save returned null. cardId={}", card.id());
            return Completable.complete();
        }

        return op.onErrorComplete(e -> {
            log.warn("[CARD-CREATE] Cache save failed. cardId={}, reason={}",
                    card.id(), e.getMessage());
            return true;
        });
    }
}