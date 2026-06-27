package pe.nom.charlygastelo.app.cardservice.application.usecase;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import pe.nom.charlygastelo.app.cardservice.domain.exception.AccountInactiveException;
import pe.nom.charlygastelo.app.cardservice.domain.exception.CardAlreadyExistsException;
import pe.nom.charlygastelo.app.cardservice.domain.exception.CustomerInactiveException;
import pe.nom.charlygastelo.app.cardservice.domain.exception.OverdueDebtException;
import pe.nom.charlygastelo.app.cardservice.domain.model.AccountType;
import pe.nom.charlygastelo.app.cardservice.domain.model.Card;
import pe.nom.charlygastelo.app.cardservice.domain.model.CardType;
import pe.nom.charlygastelo.app.cardservice.domain.model.Customer;
import pe.nom.charlygastelo.app.cardservice.domain.port.*;

@RequiredArgsConstructor
@Slf4j
public class CreateCardUseCase {

    private final CardRepositoryPort cardRepository;
    private final AccountClientPort accountClient;
    private final CustomerEventPort customerEventPort;
    private final CreditEventPort creditEventPort;
    private final AccountEventPort accountEventPort;
    private final CardProducerPort producer;

    public Single<Card> execute(Card card) {
        log.info("Starting card creation process for card {}", card);

        return validateCustomer(card.customerId())
                .flatMap(customer ->
                                                validateNoOverdueDebt(card.customerId())
                                                        .andThen(validateCardTypeRules(card, customer))
//                        validateCardTypeRules(card, customer)
                )
                .flatMap(valid ->
                        cardRepository.findByCardNumber(card.cardNumber())
                                .doOnError(e ->
                                        log.error("Error checking duplicate card {}", card.cardNumber(), e)
                                )
                                .isEmpty()
                                .flatMap(isEmpty -> {
                                    if (!isEmpty) {
                                        return Single.error(
                                                new CardAlreadyExistsException("Card number already exists")
                                        );
                                    }
                                    return cardRepository.save(card);
                                })
                )
                .flatMap(saved ->
                        producer.publishCardCreated(saved)
                                .doOnComplete(() ->
                                        log.info("CardCreatedEvent published for {}", saved.cardNumber())
                                )
                                .doOnError(e ->
                                        log.error("Error publishing event for {}: {}", saved.cardNumber(), e.getMessage(), e)
                                )
                                .andThen(Single.just(saved))
                );
    }

    // -----------------------------
    // VALIDACIONES
    // -----------------------------

    private Completable validateNoOverdueDebt(String customerId) {
        return creditEventPort.hasOverdueDebt(customerId)
                .flatMapCompletable(hasDebt -> {
                    if (hasDebt) {
                        return Completable.error(new OverdueDebtException("Customer has overdue debt"));
                    }
                    return Completable.complete();
                });
    }

    private Single<Customer> validateCustomer(String customerId) {

        log.info("Validating customer {}", customerId);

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

    private Single<Boolean> validateCardTypeRules(Card card, Customer customer) {

        if (CardType.CREDIT.equals(card.type())) {
            return validateCreditCardRules(card, customer);
        }
        return validateDebitCardRules(card, customer);
    }

    private Single<Boolean> validateCreditCardRules(Card card, Customer customer) {
        log.info("Starting validation credit card rules {}", card.id());
//        if (card.creditLimit() <= 0) {
//            return Single.error(new IllegalArgumentException("Credit limit must be greater than zero"));
//        }
        return Single.just(true);
    }

    private Single<Boolean> validateDebitCardRules(Card card, Customer customer) {
        log.info("Starting validation debit card rules {}", card.id());

        return accountEventPort.requestAccountById(card.accountId())
                .flatMap(account -> {

                    if (!account.active()) {
                        return Single.error(new AccountInactiveException("Account is inactive"));
                    }

                    if (!customer.id().equals(account.customerId())) {
                        return Single.error(new IllegalArgumentException("Account does not belong to customer"));
                    }

                    if (account.type() == AccountType.FIXED_TERM) {
                        return Single.error(new IllegalArgumentException("Fixed-term accounts cannot have debit cards"));
                    }

                    return Single.just(true);
                });
    }
}
