package pe.nom.charlygastelo.app.cardservice.domain.port.repository;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import pe.nom.charlygastelo.app.cardservice.domain.model.DebitCard;

import java.util.List;

public interface DebitCardRepositoryPort {

    Single<DebitCard> save(DebitCard card);

    Maybe<DebitCard> findById(String cardId);

    Maybe<DebitCard> findByAccountId(String accountId);

    Single<List<DebitCard>> findByCustomerId(String customerId);

    Single<List<DebitCard>> findAll();

    Completable deleteById(String cardId);

}