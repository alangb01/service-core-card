package pe.nom.charlygastelo.app.cardservice.application.usecase;

import io.reactivex.rxjava3.core.Maybe;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import pe.nom.charlygastelo.app.cardservice.domain.exception.CardNotFoundException;
import pe.nom.charlygastelo.app.cardservice.domain.model.Card;
import pe.nom.charlygastelo.app.cardservice.domain.port.CardCachePort;
import pe.nom.charlygastelo.app.cardservice.domain.port.CardRepositoryPort;

@Slf4j
@RequiredArgsConstructor
public class GetCardUseCase {

    private final CardRepositoryPort repository;
    private final CardCachePort cache;

    public Maybe<Card> byId(String id) {

        log.info("[CARD-GET] Searching card by ID {}", id);

        return cache.getById(id)
                .doOnSuccess(card ->
                        log.info("[CARD-GET] Card {} found in cache", id)
                )
                .doOnComplete(() ->
                        log.debug("[CARD-GET] Card {} not found in cache", id)
                )
                .onErrorResumeNext(e -> {
                    log.warn("[CARD-GET] Cache get failed. cardId={}, reason={}", id, e.getMessage());
                    return Maybe.empty();
                })
                .switchIfEmpty(
                        repository.findById(id)
                                .doOnSuccess(card ->
                                        log.info("[CARD-GET] Card {} found in MongoDB", id)
                                )
                                .doOnError(e ->
                                        log.error("[CARD-GET] Error accessing MongoDB for {}: {}", id, e.getMessage(), e)
                                )
                                .flatMap(card ->
                                        cache.save(card)
                                                .doOnComplete(() ->
                                                        log.debug("[CARD-GET] Card {} cached", id)
                                                )
                                                .onErrorComplete(e -> {
                                                    log.warn("[CARD-GET] Cache save failed. cardId={}, reason={}",
                                                            id, e.getMessage());
                                                    return true;
                                                })
                                                .andThen(Maybe.just(card))
                                )
                )
                .switchIfEmpty(
                        Maybe.error(new CardNotFoundException("Card not found: " + id))
                );
    }

    public Maybe<Card> byCardNumber(String cardNumber) {

        log.info("[CARD-GET] Searching card by NUMBER {}", cardNumber);

        return cache.getByCardNumber(cardNumber)
                .doOnSuccess(card ->
                        log.info("[CARD-GET] Card {} found in cache", cardNumber)
                )
                .doOnComplete(() ->
                        log.debug("[CARD-GET] Card {} not found in cache", cardNumber)
                )
                .onErrorResumeNext(e -> {
                    log.warn("[CARD-GET] Cache get failed. cardNumber={}, reason={}", cardNumber, e.getMessage());
                    return Maybe.empty();
                })
                .switchIfEmpty(
                        repository.findByCardNumber(cardNumber)
                                .doOnSuccess(card ->
                                        log.info("[CARD-GET] Card {} found in MongoDB", cardNumber)
                                )
                                .doOnError(e ->
                                        log.error("[CARD-GET] Error accessing MongoDB for {}: {}", cardNumber, e.getMessage(), e)
                                )
                                .flatMap(card ->
                                        cache.save(card)
                                                .doOnComplete(() ->
                                                        log.debug("[CARD-GET] Card {} cached", cardNumber)
                                                )
                                                .onErrorComplete(e -> {
                                                    log.warn("[CARD-GET] Cache save failed. cardNumber={}, reason={}",
                                                            cardNumber, e.getMessage());
                                                    return true;
                                                })
                                                .andThen(Maybe.just(card))
                                )
                )
                .switchIfEmpty(
                        Maybe.error(new CardNotFoundException("Card not found: " + cardNumber))
                );
    }
}
