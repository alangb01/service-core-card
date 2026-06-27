package pe.nom.charlygastelo.app.cardservice.application.usecase;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import pe.nom.charlygastelo.app.cardservice.domain.exception.CardNotFoundException;
import pe.nom.charlygastelo.app.cardservice.domain.model.Card;
import pe.nom.charlygastelo.app.cardservice.domain.model.CardStatus;
import pe.nom.charlygastelo.app.cardservice.domain.port.CardProducerPort;
import pe.nom.charlygastelo.app.cardservice.domain.port.CardRepositoryPort;

@Slf4j
@RequiredArgsConstructor
public class BlockCardUseCase {

    private final CardRepositoryPort repository;
    private final CardProducerPort producer;

    public Completable execute(String cardId) {
        log.info("Starting card block process for card {}", cardId);

        return repository.findById(cardId)
                .switchIfEmpty(Single.error(new CardNotFoundException("Card not found: " + cardId)))
                .flatMap(card -> {
                    if (card.status() == CardStatus.BLOCKED) {
                        return Single.error(new IllegalStateException("Card is already blocked"));
                    }
                    Card updated = card.withStatus(CardStatus.BLOCKED);
                    return repository.save(updated);
                })
                .flatMapCompletable(updated ->
                        producer.publishCardBlocked(updated)
                                .doOnComplete(() ->
                                        log.info("CardBlockedEvent published for {}", updated.cardNumber())
                                )
                                .doOnError(e ->
                                        log.error("Error publishing CardBlockedEvent for {}: {}",
                                                updated.cardNumber(), e.getMessage(), e)
                                )
                );
    }
}
