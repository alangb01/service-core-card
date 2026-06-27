package pe.nom.charlygastelo.app.cardservice.application.usecase;

import io.reactivex.rxjava3.core.Flowable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import pe.nom.charlygastelo.app.cardservice.domain.model.Card;
import pe.nom.charlygastelo.app.cardservice.domain.port.CardRepositoryPort;

@RequiredArgsConstructor
@Slf4j
public class ListCardsUseCase {

    private final CardRepositoryPort repository;


    public Flowable<Card> all() {
        log.info("Listing all cards");
//        return repository.findAll();
        return repository.findAll()
                .doOnSubscribe(s -> log.debug("Starting MongoDB findAll()"))
                .doOnNext(c -> log.debug("cards loaded: {}", c.id()))
                .doOnComplete(() -> log.info("All cards loaded successfully"))
                .doOnError(e -> log.error("Error loading cards: {}", e.getMessage(), e));
    }

    public Flowable<Card> byCustomer(String customerId) {
        log.info("Listing customer cards");
        return repository.findByCustomerId(customerId)
                .doOnSubscribe(s -> log.debug("Starting MongoDB findByCustomer()"))
                .doOnNext(c -> log.debug("cards loaded: {}", c.id()))
                .doOnComplete(() -> log.info("Loaded successfully"))
                .doOnError(e -> log.error("Error loading : {}", e.getMessage(), e));
    }

}
