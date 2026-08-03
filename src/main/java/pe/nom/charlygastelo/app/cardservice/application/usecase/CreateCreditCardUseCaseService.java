package pe.nom.charlygastelo.app.cardservice.application.usecase;

import java.math.BigDecimal;
import java.time.Instant;

import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import pe.nom.charlygastelo.app.cardservice.application.usecase.usecase.CreateCreditCardUseCase;
import pe.nom.charlygastelo.app.cardservice.domain.exception.BusinessException;
import pe.nom.charlygastelo.app.cardservice.domain.exception.CustomerNotFoundException;
import pe.nom.charlygastelo.app.cardservice.domain.model.*;
import pe.nom.charlygastelo.app.cardservice.domain.port.cache.CreditCardCachePort;
import pe.nom.charlygastelo.app.cardservice.domain.port.client.CreditClientPort;
import pe.nom.charlygastelo.app.cardservice.domain.port.client.CustomerClientPort;
import pe.nom.charlygastelo.app.cardservice.domain.port.repository.CreditCardRepositoryPort;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.client.dto.CreateCreditRequest;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.event.CreditCardEventProducer;



@Component
@Slf4j
@RequiredArgsConstructor
public class CreateCreditCardUseCaseService implements CreateCreditCardUseCase {

        private final CustomerClientPort customerClient;
        private final CreditClientPort creditClient;
        private final CreditCardRepositoryPort repository;
        private final CreditCardCachePort redisCatalog;
        private final CreditCardEventProducer eventProducer;

        public Single<CreditCard> execute(CreditCard card, String token) {

            log.info("[CreateCreditCardUseCase] Starting credit card creation. customerId={}", card.getCustomerId());

            return validateCustomerExists(card.getCustomerId(), token)
                    .flatMap(customer -> validateNoOverdueDebt(card.getCustomerId(), token))
                    .flatMap(ignore -> validateBusinessRules(card, token))
                    .flatMap(ignore -> validateCreditLimit(card))
                    .flatMap(ignore -> generateCard(card))
                    .flatMap(repository::save)
                    .flatMap(saved -> createCreditForCard(saved, token)             // 2️⃣ crédito creado
                            .flatMap(credit -> updateCardWithCreditId(saved, credit)) // 3️⃣ tarjeta actualizada con creditId
                    )
                    .flatMap(saved -> eventProducer.publishCreditCardCreated(saved).andThen(Single.just(saved)))
                    .doOnSuccess(saved ->
                            log.info("[CreateCreditCardUseCase] Credit card created successfully. cardId={}, customerId={}",
                                    card.getId(), card.getCustomerId()))
                    .doOnError(error ->
                            log.error("[CreateCreditCardUseCase] Error creating credit card. customerId={}, reason={}",
                                    card.getCustomerId(), error.getMessage(), error));
        }

    private Single<CreditCard> updateCardWithCreditId(CreditCard card, Credit credit) {

        return repository.findById(card.getId())
                .toSingle()
                .map(updated -> card.withCreditId(credit.id()))
                .flatMap(repository::save)
                .doOnSuccess(updated ->
                        log.info("[CreateCreditCardUseCase] CreditId linked to card. cardId={}, creditId={}",
                                card.getId(), credit.id())
                )
                .doOnError(error ->
                        log.error("[CreateCreditCardUseCase] Error linking creditId to card. cardId={}, reason={}",
                                card.getId(), error.getMessage(), error)
                );
    }


    private Single<Customer> validateCustomerExists(String customerId, String token) {
        return customerClient.getCustomerById(customerId, token)
                .doOnSuccess(c -> log.debug("[CreateCreditCardUseCase] Customer exists. id={}", customerId))
                .onErrorResumeNext(error -> {
                    log.error("[CreateDebitCardUseCase] Customer not found. id={}", customerId, error);
                    return Single.error(new CustomerNotFoundException("Customer not found"));
                })
                .doOnError(e -> log.error("[CreateCreditCardUseCase] Customer not found. id={}", customerId));

    }

    private Single<Boolean> validateNoOverdueDebt(String customerId, String token) {
        return creditClient.hasOverdueDebt(customerId, token)
                .flatMap(hasDebt -> {
                    if (hasDebt) {
                        return Single.error(new BusinessException(
                                "Customer has overdue debt and cannot acquire credit products"));
                    }
                    return Single.just(false);
                })
                .doOnSuccess(x -> log.debug("[CreateCreditCardUseCase] Customer has no overdue debt. id={}", customerId));
    }

    private Single<Boolean> validateBusinessRules(CreditCard card, String token) {
        return getCustomerTypeWithFallback(card.getCustomerId(), token)
                .flatMap(customerType -> {

                    if ("PERSONAL".equals(customerType) && card.getType() == CreditCardType.BUSINESS) {
                        return Single.error(new BusinessException(
                                "Personal customers cannot have business credit cards"));
                    }

                    if ("BUSINESS".equals(customerType) && card.getType() == CreditCardType.PERSONAL) {
                        return Single.error(new BusinessException(
                                "Business customers cannot have personal credit cards"));
                    }

                    if ("PERSONAL".equals(customerType)) {
                        return validatePersonalRules(card);
                    } else {
                        return validateBusinessRulesEnterprise(card);
                    }
                });
    }

    private Single<String> getCustomerTypeWithFallback(String customerId, String token) {
        System.out.println("comprobando");
        return redisCatalog.getCustomerType(customerId)
                .filter(type -> !type.isBlank())
                .switchIfEmpty(
                        customerClient.getCustomerById(customerId, token)
                                .map(Customer::getCustomerType)
                                .map(Enum::name)
                                .flatMap(type ->{
                                    System.out.println("grabando "+type);
                                        return redisCatalog.saveCustomerType(customerId, type)
                                                .andThen(Single.just(type))
                                    ;}
                                )
                );
    }



    private Single<Boolean> validatePersonalRules(CreditCard request) {
        return repository.countByCustomerId(request.getCustomerId())
                .flatMap(count -> {
                    if (count >= 1L) {
                        return Single.error(new BusinessException(
                                "Personal customers can only have one credit card"));
                    }
                    return Single.just(true);
                });
    }

    private Single<Boolean> validateBusinessRulesEnterprise(CreditCard request) {
        return Single.just(true); // Empresas pueden tener múltiples tarjetas
    }

    private Single<Boolean> validateCreditLimit(CreditCard request) {

        if (request.getLimit() == null ||
                request.getLimit().compareTo(BigDecimal.ZERO) <= 0) {

            return Single.error(new BusinessException("Credit limit must be greater than zero"));
        }

        return Single.just(true);
    }


    private Single<CreditCard> generateCard(CreditCard request) {
        CreditCard card = CreditCard.builder()
                .id(request.getId())
                .customerId(request.getCustomerId())
                .creditId(null)
                .cardNumber(CardNumberGenerator.generateCardNumber())
                .cvv(CardNumberGenerator.generateCvv())
                .status(CardStatus.ACTIVE)
                .currency(request.getCurrency())
                .limit(request.getLimit())
                .availableCredit(request.getLimit())
                .type(request.getType())
                .createdAt(Instant.now())
                .build();
        return Single.just(card);
    }



    private Single<Credit> createCreditForCard(CreditCard card, String token) {
        CreateCreditRequest request = CreateCreditRequest.builder()
                .customerId(card.getCustomerId())
                .productId(card.getId())           // el credit se asocia a la tarjeta
                .type("CREDIT_CARD")               // lineamiento oficial
                .creditLimit(card.getLimit())      // límite de la tarjeta
                .balance(card.getLimit())
                .insterestRate(BigDecimal.valueOf(10L))
                .installment(10)
                .billingCycleDay(25)
                .build();

        return creditClient.createCredit(request, token)
                .doOnSuccess(credit ->
                        log.info("[CreateCreditCardUseCase] Credit created for card. cardId={}, creditId={}",
                                card.getId(), credit.id())
                )
                .doOnError(error ->
                        log.error("[CreateCreditCardUseCase] Error creating credit for card. cardId={}, reason={}",
                                card.getId(), error.getMessage(), error)
                );
    }

}
