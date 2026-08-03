package pe.nom.charlygastelo.app.cardservice.application.usecase;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import pe.nom.charlygastelo.app.cardservice.domain.exception.BusinessException;
import pe.nom.charlygastelo.app.cardservice.domain.model.CreditCard;
import pe.nom.charlygastelo.app.cardservice.domain.port.repository.CreditCardRepositoryPort;
import pe.nom.charlygastelo.app.cardservice.application.usecase.usecase.DeleteCreditCardUseCase;
import pe.nom.charlygastelo.app.cardservice.application.usecase.usecase.FindCreditCardUseCase;
import pe.nom.charlygastelo.app.cardservice.application.usecase.usecase.UpdateCreditCardUseCase;


import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class CreditCardUseCaseService implements
        FindCreditCardUseCase,
        UpdateCreditCardUseCase,
        DeleteCreditCardUseCase {

    private final CreditCardRepositoryPort creditCardRepositoryPort;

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
    public Single<CreditCard> update(String id, CreditCard cmd) {
        log.info("Starting credit card update. cardId={}", id);

        return creditCardRepositoryPort.findById(id)
                .switchIfEmpty(Single.error(new BusinessException("Credit card not found.")))
                .flatMap(existingCard -> {
                    existingCard.update(cmd.getLimit(),cmd.getStatus());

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