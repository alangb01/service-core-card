package pe.nom.charlygastelo.app.cardservice.domain.port.event;

import io.reactivex.rxjava3.core.Completable;
import pe.nom.charlygastelo.app.cardservice.domain.model.CardStatus;
import pe.nom.charlygastelo.app.cardservice.domain.model.CreditCard;
import pe.nom.charlygastelo.app.cardservice.domain.model.DebitCard;

public interface CardEventPublisherPort {

    Completable publishDebitCardCreated(DebitCard debitCard);

    Completable publishDebitCardStatusChanged(
            DebitCard debitCard,
            CardStatus previousStatus
    );

    Completable publishCreditCardCreated(CreditCard creditCard);

    Completable publishCreditCardStatusChanged(
            CreditCard creditCard,
            CardStatus previousStatus
    );
}