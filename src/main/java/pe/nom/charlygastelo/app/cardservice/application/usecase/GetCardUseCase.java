package pe.nom.charlygastelo.app.cardservice.application.usecase;

import io.reactivex.rxjava3.core.Maybe;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import pe.nom.charlygastelo.app.cardservice.domain.exception.CardNotFoundException;
import pe.nom.charlygastelo.app.cardservice.domain.model.Card;
import pe.nom.charlygastelo.app.cardservice.domain.port.CardCachePort;
import pe.nom.charlygastelo.app.cardservice.domain.port.CardRepositoryPort;

@RequiredArgsConstructor
@Slf4j
public class GetCardUseCase {

    private final CardRepositoryPort repository;
    private final CardCachePort cache;


    public Maybe<Card> byId(String id) {
        log.info("Searching card by ID {}", id);
        return cache.getById(id)
                .doOnSuccess(c -> log.info("Customer {} found in cache", id))
                .doOnComplete(() -> log.debug("Customer {} not found in cache", id))
                .switchIfEmpty(
                        repository.findById(id)
                                .doOnSuccess(c -> log.info("Customer {} found in MongoDB", id))
                                .doOnError(e -> log.error("Error accessing MongoDB for {}", id, e))
                                .flatMap(customer ->
                                        cache.save(customer)
                                                .doOnComplete(() -> log.debug("Customer {} cached", id))
                                                .andThen(Maybe.just(customer))
                                )
                )

                .switchIfEmpty(
                        Maybe.error(new CardNotFoundException("Card not found: " + id))
                );
    }

    public Maybe<Card> byCardNumber(String cardNumber) {
        log.info("Searching card by NUMBER {}", cardNumber);
        return cache.getByCardNumber(cardNumber)
                .doOnSuccess(c -> log.info("Card {} found in cache", cardNumber))
                .doOnComplete(() -> log.debug("Card {} not found in cache", cardNumber))

                .switchIfEmpty(
                        repository.findByCardNumber(cardNumber)
                                .doOnSuccess(c -> log.info("Card {} found in MongoDB", cardNumber))
                                .doOnError(e -> log.error("Error accessing MongoDB for {}", cardNumber, e))
                                .flatMap(customer ->
                                        cache.save(customer)
                                                .doOnComplete(() -> log.debug("Card {} cached", cardNumber))
                                                .andThen(Maybe.just(customer))
                                )
                )

                .switchIfEmpty(
                        Maybe.error(new CardNotFoundException("Card not found: " + cardNumber))
                );
    }
}
