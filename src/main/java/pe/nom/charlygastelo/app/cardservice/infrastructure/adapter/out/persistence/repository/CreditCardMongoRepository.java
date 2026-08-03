package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.persistence.repository;

import io.reactivex.rxjava3.annotations.NonNull;
import org.reactivestreams.Publisher;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.persistence.document.CreditCardDocument;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface CreditCardMongoRepository
        extends ReactiveMongoRepository<CreditCardDocument, String> {

    Mono<CreditCardDocument> findByCreditId(String creditId);

    Mono<CreditCardDocument> findByCardNumber(String cardNumber);
    Flux<CreditCardDocument> findByCustomerId(String customerId);

    Mono<Long> countByCustomerId(String customerId);
}