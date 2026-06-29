package pe.nom.charlygastelo.app.cardservice.application.usecase;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import pe.nom.charlygastelo.app.cardservice.domain.exception.CardNotFoundException;
import pe.nom.charlygastelo.app.cardservice.domain.model.Card;
import pe.nom.charlygastelo.app.cardservice.domain.model.CardStatus;
import pe.nom.charlygastelo.app.cardservice.domain.port.CardCachePort;
import pe.nom.charlygastelo.app.cardservice.domain.port.CardProducerPort;
import pe.nom.charlygastelo.app.cardservice.domain.port.CardRepositoryPort;

@Slf4j
@RequiredArgsConstructor
public class BlockCardUseCase {

    private final CardRepositoryPort repository;
    private final CardProducerPort producer;
    private final CardCachePort cache;

    public Completable execute(String cardId) {

        log.info("[CARD-BLOCK] Starting block process. cardId={}", cardId);

        return repository.findById(cardId)
                .switchIfEmpty(Single.error(
                        new CardNotFoundException("Card not found: " + cardId)
                ))
                .flatMap(card -> {

                    if (card.status() == CardStatus.BLOCKED) {
                        return Single.error(new IllegalStateException("Card is already blocked"));
                    }

                    Card updated = card.withStatus(CardStatus.BLOCKED);

                    return repository.save(updated)
                            .doOnSuccess(c ->
                                    log.info("[CARD-BLOCK] Card status updated in MongoDB. cardId={}", c.id())
                            );
                })
                .flatMap(saved ->
                        cache.delete(saved.id())
                                .onErrorComplete(e -> {
                                    log.warn("[CARD-BLOCK] Cache eviction failed. cardId={}, reason={}",
                                            saved.id(), e.getMessage());
                                    return true;
                                })
                                .andThen(cache.save(saved)
                                        .onErrorComplete(e -> {
                                            log.warn("[CARD-BLOCK] Cache save failed. cardId={}, reason={}",
                                                    saved.id(), e.getMessage());
                                            return true;
                                        })
                                )
                                .andThen(Single.just(saved))
                )
                .flatMapCompletable(saved ->
                        producer.publishCardBlocked(saved)
                                .doOnComplete(() ->
                                        log.info("[CARD-BLOCK] CardBlockedEvent published. cardId={}", saved.id())
                                )
                                .doOnError(e ->
                                        log.error("[CARD-BLOCK] Error publishing CardBlockedEvent. cardId={}, reason={}",
                                                saved.id(), e.getMessage(), e)
                                )
                )
                .doOnComplete(() ->
                        log.info("[CARD-BLOCK] Card blocked successfully. cardId={}", cardId)
                )
                .doOnError(e ->
                        log.error("[CARD-BLOCK] Error blocking card. cardId={}, reason={}",
                                cardId, e.getMessage(), e)
                );
    }
}
