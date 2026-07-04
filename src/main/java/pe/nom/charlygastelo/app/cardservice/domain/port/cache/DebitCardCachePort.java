package pe.nom.charlygastelo.app.cardservice.domain.port.cache;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Maybe;
import pe.nom.charlygastelo.app.cardservice.domain.model.DebitCard;

public interface DebitCardCachePort {
    Maybe<DebitCard> getById(String id);

    Maybe<DebitCard> getByCardNumber(String number);

    Completable save(DebitCard debitCard);

    Completable delete(String id);

}
