package pe.nom.charlygastelo.app.cardservice.domain.port.event;

import io.reactivex.rxjava3.core.Completable;

public interface TransactionEventPort {
    Completable publishTransactionFailed(String transactionId, String customerId, String reason);
}