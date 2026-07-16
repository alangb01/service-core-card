package pe.nom.charlygastelo.app.cardservice.domain.port.event;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.CompletableSource;
import pe.nom.charlygastelo.app.cardservice.domain.model.CardStatus;
import pe.nom.charlygastelo.app.cardservice.domain.model.CreditCard;
import pe.nom.charlygastelo.app.cardservice.domain.model.DebitCard;
import pe.nom.charlygastelo.app.cardservice.domain.model.Transaction;

public interface DebitCardEventProducerPort {

    Completable publishDebitCardCreated(DebitCard debitCard);

    Completable publishDebitCardStatusChanged(
            DebitCard debitCard,
            CardStatus previousStatus
    );


    CompletableSource publishDebitCardPaymentOccurred(DebitCard debitCard, Transaction transaction);

    CompletableSource publishDebitCardPurchaseOccurred(DebitCard debitCard, Transaction transaction);
}