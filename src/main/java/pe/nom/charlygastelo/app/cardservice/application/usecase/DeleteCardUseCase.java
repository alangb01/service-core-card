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

        log.info("[CARD-DELETE] Starting deletion process. cardId={}", cardId);

        return getCard(cardId)
                .flatMap(card ->
                        repository.deleteById(cardId)
                                .doOnComplete(() ->
                                        log.info("[CARD-DELETE] Card deleted from MongoDB. cardId={}", cardId)
                                )
                                .andThen(cache.delete(cardId)
                                        .onErrorComplete(e -> {
                                            log.warn("[CARD-DELETE] Cache eviction failed. cardId={}, reason={}",
                                                    cardId, e.getMessage());
                                            return true;
                                        })
                                )
                                .andThen(Single.just(card))
                )
                .flatMapCompletable(deleted ->
                        producer.publishCardDeleted(deleted)
                                .doOnComplete(() ->
                                        log.info("[CARD-DELETE] CardDeletedEvent published. cardId={}", deleted.id())
                                )
                                .doOnError(e ->
                                        log.error("[CARD-DELETE] Error publishing CardDeletedEvent. cardId={}, reason={}",
                                                deleted.id(), e.getMessage(), e)
                                )
                )
                .doOnError(e ->
                        log.error("[CARD-DELETE] Error deleting card. cardId={}, reason={}",
                                cardId, e.getMessage(), e)
                );
    }

    private Single<Card> getCard(String cardId) {

        log.info("[CARD-DELETE] Retrieving card. cardId={}", cardId);

        return cache.getById(cardId)
                .doOnSuccess(card ->
                        log.info("[CARD-DELETE] Card found in cache. cardId={}", cardId)
                )
                .onErrorComplete(e -> {
                    log.warn("[CARD-DELETE] Cache get failed. Falling back to MongoDB. cardId={}, reason={}",
                            cardId, e.getMessage());
                    return true;
                })
                .switchIfEmpty(
                        repository.findById(cardId)
                                .switchIfEmpty(Single.error(
                                        new CardNotFoundException("Card not found: " + cardId)
                                ))
                                .flatMap(card ->
                                        safeCacheSave(card)
                                                .andThen(Single.just(card))
                                )
                );
    }

    private Completable safeCacheSave(Card card) {

        Completable op = cache.save(card);

        if (op == null) {
            log.warn("[CARD-DELETE] CardCachePort.save returned null. Skipping cache save. cardId={}",
                    card.id());
            return Completable.complete();
        }

        return op.onErrorComplete(e -> {
            log.warn("[CARD-DELETE] Cache save failed. cardId={}, reason={}",
                    card.id(), e.getMessage());
            return true;
        });
    }
}
