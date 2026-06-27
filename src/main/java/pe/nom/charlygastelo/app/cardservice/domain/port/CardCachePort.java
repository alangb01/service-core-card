package pe.nom.charlygastelo.app.cardservice.domain.port;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Maybe;
import pe.nom.charlygastelo.app.cardservice.domain.model.Card;

public interface CardCachePort {
    Maybe<Card> getById(String id);

    Maybe<Card> getByCardNumber(String number);

    Completable save(Card customer);

    Completable delete(String id);

}
