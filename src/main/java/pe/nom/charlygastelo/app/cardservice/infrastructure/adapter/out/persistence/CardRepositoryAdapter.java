package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.persistence;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import pe.nom.charlygastelo.app.cardservice.domain.model.Card;
import pe.nom.charlygastelo.app.cardservice.domain.port.CardRepositoryPort;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.persistence.mapper.CardPersistenceMapper;

@RequiredArgsConstructor
public class CardRepositoryAdapter implements CardRepositoryPort {
    private final ReactiveCardRepository repository;
    private final CardPersistenceMapper mapper;

    @Override
    public Single<Card> save(Card card) {
        return Single.fromPublisher(
                repository.save(mapper.toDocument(card)).map(mapper::toDomain)
        );
    }

    @Override
    public Maybe<Card> findById(String id) {
        return Maybe.fromPublisher(
                repository.findById(id).map(mapper::toDomain)
        );
    }

    @Override
    public Maybe<Card> findByCardNumber(String cardNumber) {
        return  Maybe.fromPublisher(
                repository.findByCardNumber(cardNumber).map(mapper::toDomain)
        );
    }

    @Override
    public Flowable<Card> findByCustomerId(String customerId) {
        return Flowable.fromPublisher(repository.findByCustomerId(customerId).map(mapper::toDomain));
    }

    @Override
    public Flowable<Card> findAll() {
        return Flowable.fromPublisher(repository.findAll().map(mapper::toDomain));
    }

    @Override
    public Completable deleteById(String id) {
        return Completable.fromPublisher(repository.deleteById(id));
    }

    @Override
    public Maybe<Card> findByCustomerIdAndCardTypeAndCardNumber(String customerId, String cardType, String cardNumber) {
        return null;
    }

    @Override
    public Single<Boolean> existsById(String id) {
        return  Single.fromPublisher(
                repository.existsById(id)
        );
    }


}
