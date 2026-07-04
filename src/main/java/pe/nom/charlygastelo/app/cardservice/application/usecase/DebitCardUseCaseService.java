package pe.nom.charlygastelo.app.cardservice.application.usecase;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pe.nom.charlygastelo.app.cardservice.domain.exception.BusinessException;
import pe.nom.charlygastelo.app.cardservice.domain.model.CardStatus;
import pe.nom.charlygastelo.app.cardservice.domain.model.DebitCard;
import pe.nom.charlygastelo.app.cardservice.domain.port.repository.DebitCardRepositoryPort;
import pe.nom.charlygastelo.app.cardservice.domain.port.usecase.CreateDebitCardUseCase;
import pe.nom.charlygastelo.app.cardservice.domain.port.usecase.DeleteDebitCardUseCase;
import pe.nom.charlygastelo.app.cardservice.domain.port.usecase.FindDebitCardUseCase;
import pe.nom.charlygastelo.app.cardservice.domain.port.usecase.UpdateDebitCardUseCase;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class DebitCardUseCaseService implements CreateDebitCardUseCase,
        FindDebitCardUseCase,
        UpdateDebitCardUseCase,
        DeleteDebitCardUseCase {

    private final DebitCardRepositoryPort debitCardRepositoryPort;

    @Override
    public Single<DebitCard> create(DebitCard request) {
        log.info("Starting debit card creation. customerId={}, accountId={}",
                request.getCustomerId(), request.getAccountId());

        DebitCard debitCard = DebitCard.builder()
                .customerId(request.getCustomerId())
                .accountId(request.getAccountId())
                .status(CardStatus.ACTIVE)
                .primary(Boolean.TRUE.equals(request.getPrimary()))
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        return debitCardRepositoryPort.save(debitCard)

                .doOnSuccess(response -> log.info(
                        "Debit card created successfully. cardId={}, customerId={}",
                        response.getId(), response.getCustomerId()));
    }

    @Override
    public Maybe<DebitCard> findById(String id) {
        log.debug("Finding debit card by id. cardId={}", id);

        return debitCardRepositoryPort.findById(id);
    }

    @Override
    public Single<List<DebitCard>> findAll() {
        log.debug("Finding all debit cards.");

        return debitCardRepositoryPort.findAll();
    }

    @Override
    public Single<List<DebitCard>> findByCustomerId(String customerId) {
        log.debug("Finding debit cards by customerId={}", customerId);

        return debitCardRepositoryPort.findByCustomerId(customerId);
    }

    @Override
    public Maybe<DebitCard> findByAccountId(String accountId) {
        log.debug("Finding debit card by accountId={}", accountId);

        return debitCardRepositoryPort.findByAccountId(accountId);
    }

    @Override
    public Single<DebitCard> update(String id, DebitCard request) {
        log.info("Starting debit card update. cardId={}", id);

        return debitCardRepositoryPort.findById(id)
                .switchIfEmpty(Single.error(new BusinessException("Debit card not found.")))
                .flatMap(existingCard -> {
                    if (request.getStatus() != null) {
                        existingCard.updateStatus(request.getStatus());
                    }

                    if (request.getPrimary() != null) {
                        if (request.getPrimary()) {
                            existingCard.setPrimary();
                        } else {
                            existingCard.removePrimary();
                        }
                    }

                    return debitCardRepositoryPort.save(existingCard);
                })
                .doOnSuccess(response -> log.info(
                        "Debit card updated successfully. cardId={}", response.getId()));
    }

    @Override
    public Completable delete(String id) {
        log.info("Deleting debit card. cardId={}", id);

        return debitCardRepositoryPort.findById(id)
                .switchIfEmpty(Single.error(new BusinessException("Debit card not found.")))
                .flatMapCompletable(card -> debitCardRepositoryPort.deleteById(id))
                .doOnComplete(() -> log.info("Debit card deleted successfully. cardId={}", id));
    }
}