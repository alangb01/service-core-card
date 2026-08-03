package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.persistence.adapter;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;
import pe.nom.charlygastelo.app.cardservice.domain.model.CreditCard;
import pe.nom.charlygastelo.app.cardservice.domain.port.repository.CreditCardRepositoryPort;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.persistence.mapper.CardPersistenceMapper;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.persistence.repository.CreditCardMongoRepository;

import java.util.List;

@Repository
@RequiredArgsConstructor
@Slf4j
public class CreditCardPersistenceAdapter implements CreditCardRepositoryPort {

    private final CreditCardMongoRepository repository;
    private final CardPersistenceMapper mapper;

    @Override
    public Single<CreditCard> save(CreditCard creditCard) {
        log.debug("Saving credit card. customerId={}, creditId={}",
                creditCard.getCustomerId(), creditCard.getCreditId());

        return Single.fromPublisher(
                repository.save(mapper.toDocument(creditCard))
                        .map(mapper::toDomain)
        );
    }

    @Override
    public Maybe<CreditCard> findById(String id) {
        log.debug("Finding credit card by id. id={}", id);

        return Maybe.fromPublisher(
                repository.findById(id)
                        .map(mapper::toDomain)
        );
    }

    @Override
    public Flowable<CreditCard> findAll() {
        log.debug("Finding all credit cards.");

        return Flowable.fromPublisher(
                repository.findAll().map(mapper::toDomain)
        );
    }

    @Override
    public Single<List<CreditCard>> findByCustomerId(String customerId) {
        log.debug("Finding credit cards by customerId={}", customerId);

        return Flowable.fromPublisher(repository.findByCustomerId(customerId).map(mapper::toDomain)).toList();
    }

    @Override
    public Maybe<CreditCard> findByCreditId(String creditId) {
        log.debug("Finding credit card by creditId={}", creditId);

        return Maybe.fromPublisher(
                repository.findByCreditId(creditId)
                        .map(mapper::toDomain)
        );
    }

    @Override
    public Maybe<CreditCard> findByCardNumber(String cardNumber) {
        return Maybe.fromPublisher(
                repository.findByCardNumber(cardNumber)
                        .map(mapper::toDomain)
        );
    }

    @Override
    public Completable deleteById(String id) {
        log.debug("Deleting credit card. id={}", id);

        return Completable.fromPublisher(
                repository.deleteById(id)
        );
    }

    @Override
    public Single<Long> countByCustomerId(String customerId) {
        return Single.fromPublisher(
            repository.countByCustomerId(customerId)
        );
    }


}