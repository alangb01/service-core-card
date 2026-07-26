package pe.nom.charlygastelo.app.cardservice.application.usecase.transaction;

import io.reactivex.rxjava3.core.Completable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import pe.nom.charlygastelo.app.cardservice.domain.model.Transaction;
import pe.nom.charlygastelo.app.cardservice.domain.model.TransactionType;

@Component
@RequiredArgsConstructor
@Slf4j
public class CreatedCardTransactionUseCase {
    private final CreditCardChargeUseCase creditCardChargeUseCase;
    private final CreditCardPaymentUseCase creditCardPaymentUseCase;
    private final DebitCardPaymentUseCase debitCardPaymentUseCase;
    private final DebitCardPurchaseUseCase debitCardPurchaseUseCase;

    public boolean isCardServiceResponsible(TransactionType type) {
        return switch (type) {
            case CREDIT_CARD_CHARGE,
//                 CREDIT_CARD_INTEREST,
                 CREDIT_CARD_PAYMENT,

                 //DEBIT CARD
                 DEBIT_CARD_PAYMENT,
                 DEBIT_CARD_PURCHASE,
                 //YANKI
                 YANKI_PAYMENT,
                 YANKI_SEND,
                 YANKI_RECEIVE
                    -> true;
            default -> false;
        };
    }

    public Completable execute(Transaction tx) {
        log.info("[CARD] Routing txId={} type={} to correct use case", tx.id(), tx.type());

        return switch (tx.type()) {
            case CREDIT_CARD_CHARGE -> creditCardChargeUseCase.execute(tx);

//            case CREDIT_CARD_INTEREST -> creditCardInterestUseCase.execute(tx);

            case CREDIT_CARD_PAYMENT -> creditCardPaymentUseCase.execute(tx);

            case DEBIT_CARD_PAYMENT -> debitCardPaymentUseCase.execute(tx);

            case DEBIT_CARD_PURCHASE -> debitCardPurchaseUseCase.execute(tx);

//            case YANKI_PAYMENT -> yankiPaymentUseCase.execute(tx);

            default -> {
                log.warn("[ACCOUNT] txId={} type={} ignored (not account responsibility)", tx.id(), tx.type());
                yield Completable.complete();
            }
        };
    }
}
