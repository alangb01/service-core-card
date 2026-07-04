package pe.nom.charlygastelo.app.cardservice.application.usecase;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pe.nom.charlygastelo.app.cardservice.domain.exception.BusinessException;
import pe.nom.charlygastelo.app.cardservice.domain.model.CardStatus;
import pe.nom.charlygastelo.app.cardservice.domain.model.CreditCard;
import pe.nom.charlygastelo.app.cardservice.domain.port.repository.CreditCardRepositoryPort;
import pe.nom.charlygastelo.app.cardservice.domain.port.usecase.CreateCreditCardUseCase;
import pe.nom.charlygastelo.app.cardservice.domain.port.usecase.DeleteCreditCardUseCase;
import pe.nom.charlygastelo.app.cardservice.domain.port.usecase.FindCreditCardUseCase;
import pe.nom.charlygastelo.app.cardservice.domain.port.usecase.UpdateCreditCardUseCase;


import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CreditCardUseCaseService implements CreateCreditCardUseCase,
        FindCreditCardUseCase,
        UpdateCreditCardUseCase,
        DeleteCreditCardUseCase {

    private final CreditCardRepositoryPort creditCardRepositoryPort;

    @Override
    public Single<CreditCard> create(CreditCard request) {
        log.info("Starting credit card creation. customerId={}, creditId={}",
                request.getCustomerId(), request.getCreditId());

        CreditCard creditCard = CreditCard.builder()
                .customerId(request.getCustomerId())
                .creditId(request.getCreditId())
                .status(CardStatus.ACTIVE)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        return creditCardRepositoryPort.save(creditCard)
                .doOnSuccess(response -> log.info(
                        "Credit card created successfully. cardId={}, customerId={}",
                        response.getId(), response.getCustomerId()));
    }

    @Override
    public Maybe<CreditCard> findById(String id) {
        log.debug("Finding credit card by id. cardId={}", id);

        return creditCardRepositoryPort.findById(id);
    }

    @Override
    public Single<List<CreditCard>> findAll() {
        log.debug("Finding all credit cards.");

        return creditCardRepositoryPort.findAll().toList();
    }

    @Override
    public Single<List<CreditCard>> findByCustomerId(String customerId) {
        log.debug("Finding credit cards by customerId={}", customerId);

        return creditCardRepositoryPort.findByCustomerId(customerId);

    }

    @Override
    public Single<CreditCard> findByCreditId(String creditId) {
        log.debug("Finding credit cards by creditId={}", creditId);

        return creditCardRepositoryPort.findByCreditId(creditId).toSingle();
    }

    @Override
    public Single<CreditCard> update(String id, CreditCard request) {
        log.info("Starting credit card update. cardId={}", id);

        return creditCardRepositoryPort.findById(id)
                .switchIfEmpty(Single.error(new BusinessException("Credit card not found.")))
                .flatMap(existingCard -> {
                    if (request.getStatus() != null) {
                        existingCard.setStatus(request.getStatus());
                    }

                    return creditCardRepositoryPort.save(existingCard);
                })
                .doOnSuccess(response -> log.info(
                        "Credit card updated successfully. cardId={}", response.getId()));
    }

    @Override
    public Completable delete(String id) {
        log.info("Deleting credit card. cardId={}", id);

        return creditCardRepositoryPort.findById(id)
                .switchIfEmpty(Single.error(new BusinessException("Credit card not found.")))
                .flatMapCompletable(card -> creditCardRepositoryPort.deleteById(id))
                .doOnComplete(() -> log.info("Credit card deleted successfully. cardId={}", id));
    }
}