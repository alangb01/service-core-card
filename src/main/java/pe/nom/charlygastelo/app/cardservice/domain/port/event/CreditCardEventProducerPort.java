package pe.nom.charlygastelo.app.cardservice.domain.port.event;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.CompletableSource;
import pe.nom.charlygastelo.app.cardservice.domain.model.CardStatus;
import pe.nom.charlygastelo.app.cardservice.domain.model.CreditCard;
import pe.nom.charlygastelo.app.cardservice.domain.model.DebitCard;
import pe.nom.charlygastelo.app.cardservice.domain.model.Transaction;

public interface CreditCardEventProducerPort {

    Completable publishCreditCardCreated(CreditCard creditCard);

    Completable publishCreditCardStatusChanged(
            CreditCard creditCard,
            CardStatus previousStatus
    );

    Completable publishCreditCardChargeOccurred(
            CreditCard creditCard,
            Transaction transaction
    );

    CompletableSource publishCreditCardPaymentOccurred(CreditCard creditCard, Transaction transaction);

}