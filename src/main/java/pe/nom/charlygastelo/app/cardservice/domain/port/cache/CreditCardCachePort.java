package pe.nom.charlygastelo.app.cardservice.domain.port.cache;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Maybe;
import pe.nom.charlygastelo.app.cardservice.domain.model.CreditCard;

public interface CreditCardCachePort {
    Maybe<CreditCard> getById(String id);

    Maybe<CreditCard> getByCardNumber(String number);

    Completable save(CreditCard customer);

    Completable delete(String id);

}
