package pe.nom.charlygastelo.app.cardservice.domain.port.event;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.CompletableSource;
import io.reactivex.rxjava3.core.Single;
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

    //REQUEST
    Completable publishDebitCardResponse(String correlationId, DebitCard debitCard);
    Completable publishDebitCardNotFoundResponse( String correlationId,String debitCardId, String reason);

    //TRANSACTION
    CompletableSource publishDebitCardPaymentOccurred(DebitCard debitCard, Transaction transaction);

    CompletableSource publishDebitCardPurchaseOccurred(DebitCard debitCard, Transaction transaction);

    //TRANSACTION FOR YANKI
    CompletableSource publishDebitCardAccountsResolved(Transaction transaction, DebitCard sourceDebitCard, DebitCard targetDebitCard);


}