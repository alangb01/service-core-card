package pe.nom.charlygastelo.app.cardservice.domain.port;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import pe.nom.charlygastelo.app.cardservice.domain.model.Card;

public interface CardRepositoryPort {

    Single<Card> save(Card card);

    Maybe<Card> findById(String id);

    Maybe<Card> findByCardNumber(String cardNumber);

    Flowable<Card> findByCustomerId(String customerId);

    Flowable<Card> findAll();

    Completable deleteById(String id);

    Maybe<Card> findByCustomerIdAndCardTypeAndCardNumber(String customerId, String cardType, String cardNumber);

    Single<Boolean> existsById(String id);
}
