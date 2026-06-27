package pe.nom.charlygastelo.app.cardservice.application.usecase;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import pe.nom.charlygastelo.app.cardservice.domain.exception.CardNotFoundException;
import pe.nom.charlygastelo.app.cardservice.domain.model.Card;
import pe.nom.charlygastelo.app.cardservice.domain.port.CardCachePort;
import pe.nom.charlygastelo.app.cardservice.domain.port.CardProducerPort;
import pe.nom.charlygastelo.app.cardservice.domain.port.CardRepositoryPort;

@Slf4j
@RequiredArgsConstructor
public class DeleteCardUseCase {

    private final CardRepositoryPort repository;
    private final CardCachePort cache;
    private final CardProducerPort producer;

    public Completable execute(String cardId) {
        log.info("Starting deletion process for card {}", cardId);

        return getCard(cardId)
                .flatMap(card ->
                        repository.deleteById(cardId)
                                .andThen(cache.delete(cardId))
                                .andThen(Single.just(card))
                )
                .flatMapCompletable(deleted ->
                        producer.publishCardDeleted(deleted)
                                .doOnComplete(() ->
                                        log.info("CardDeletedEvent published for {}", deleted.cardNumber())
                                )
                                .doOnError(e ->
                                        log.error("Error publishing CardDeletedEvent for {}: {}",
                                                deleted.cardNumber(), e.getMessage(), e)
                                )
                );
    }

    private Single<Card> getCard(String cardId) {
        return cache.getById(cardId)
                .switchIfEmpty(
                        repository.findById(cardId)
                                .switchIfEmpty(Single.error(new CardNotFoundException("Card not found: " + cardId)))
                                .flatMap(card -> cache.save(card).andThen(Single.just(card)))
                );
    }
}
