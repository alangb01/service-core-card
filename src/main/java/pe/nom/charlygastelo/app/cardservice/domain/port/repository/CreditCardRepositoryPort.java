package pe.nom.charlygastelo.app.cardservice.domain.port.repository;

import io.micrometer.core.instrument.config.MeterFilter;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import pe.nom.charlygastelo.app.cardservice.domain.model.CreditCard;

import java.util.List;

public interface CreditCardRepositoryPort {

    Single<CreditCard> save(CreditCard card);

    Flowable<CreditCard> findAll();

    Maybe<CreditCard> findById(String cardId);

    Maybe<CreditCard> findByCreditId(String creditId);

    Maybe<CreditCard> findByCardNumber(String cardNumber);

    Single<List<CreditCard>> findByCustomerId(String customerId);

    Completable deleteById(String id);

    Single<Long> countByCustomerId(String customerId);
}
