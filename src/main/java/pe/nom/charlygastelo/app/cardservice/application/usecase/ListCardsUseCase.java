package pe.nom.charlygastelo.app.cardservice.application.usecase;

import io.reactivex.rxjava3.core.Flowable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import pe.nom.charlygastelo.app.cardservice.domain.model.Card;
import pe.nom.charlygastelo.app.cardservice.domain.port.CardCachePort;
import pe.nom.charlygastelo.app.cardservice.domain.port.CardRepositoryPort;

@Slf4j
@RequiredArgsConstructor
public class ListCardsUseCase {

    private final CardRepositoryPort repository;
    private final CardCachePort cache;

    public Flowable<Card> all() {

        log.info("[CARD-LIST] Listing all cards");

        return repository.findAll()
                .doOnSubscribe(s ->
                        log.debug("[CARD-LIST] Starting MongoDB findAll()")
                )
                .flatMap(card ->
                        cache.save(card)
                                .onErrorComplete(e -> {
                                    log.warn("[CARD-LIST] Cache save failed. cardId={}, reason={}",
                                            card.id(), e.getMessage());
                                    return true;
                                })
                                .andThen(Flowable.just(card))
                )
                .doOnNext(card ->
                        log.debug("[CARD-LIST] Card loaded: {}", card.id())
                )
                .doOnComplete(() ->
                        log.info("[CARD-LIST] All cards loaded successfully")
                )
                .doOnError(e ->
                        log.error("[CARD-LIST] Error loading cards: {}", e.getMessage(), e)
                );
    }

    public Flowable<Card> byCustomer(String customerId) {

        log.info("[CARD-LIST] Listing cards for customer {}", customerId);

        return repository.findByCustomerId(customerId)
                .doOnSubscribe(s ->
                        log.debug("[CARD-LIST] Starting MongoDB findByCustomerId()")
                )
                .flatMap(card ->
                        cache.save(card)
                                .onErrorComplete(e -> {
                                    log.warn("[CARD-LIST] Cache save failed. cardId={}, reason={}",
                                            card.id(), e.getMessage());
                                    return true;
                                })
                                .andThen(Flowable.just(card))
                )
                .doOnNext(card ->
                        log.debug("[CARD-LIST] Card loaded: {}", card.id())
                )
                .doOnComplete(() ->
                        log.info("[CARD-LIST] Cards for customer {} loaded successfully", customerId)
                )
                .doOnError(e ->
                        log.error("[CARD-LIST] Error loading cards for {}: {}", customerId, e.getMessage(), e)
                );
    }
}
