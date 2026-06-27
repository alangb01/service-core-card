package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.persistence;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ReactiveCardRepository
        extends ReactiveMongoRepository<CardDocument, String> {

    Mono<CardDocument> findByCardNumber(String cardNumber);

    Flux<CardDocument> findByCustomerId(String customerId);
}
