package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.persistence.repository;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.persistence.document.CreditCardDocument;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.persistence.document.DebitCardDocument;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface DebitCardMongoRepository
        extends ReactiveMongoRepository<DebitCardDocument, String> {

    Mono<DebitCardDocument> findByAccountId(String accountId);
    Mono<CreditCardDocument> findByCardNumber(String cardNumber);
    Flux<DebitCardDocument> findByCustomerId(String customerId);
}