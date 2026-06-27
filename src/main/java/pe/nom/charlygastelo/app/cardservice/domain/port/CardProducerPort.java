package pe.nom.charlygastelo.app.cardservice.domain.port;

import io.reactivex.rxjava3.core.Completable;
import pe.nom.charlygastelo.app.cardservice.domain.model.Card;

public interface CardProducerPort {
    Completable publishCardCreated(Card customer);

    Completable publishCardUpdated(Card customer);

    Completable publishCardDeleted(Card customer);

    Completable publishCardBlocked(Card customer);
}
