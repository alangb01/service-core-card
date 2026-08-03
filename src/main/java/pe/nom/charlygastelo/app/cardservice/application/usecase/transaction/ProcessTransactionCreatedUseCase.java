package pe.nom.charlygastelo.app.cardservice.application.usecase.transaction;

import io.reactivex.rxjava3.core.Completable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import pe.nom.charlygastelo.app.cardservice.domain.model.Transaction;

@Component
@RequiredArgsConstructor
@Slf4j
public class ProcessTransactionCreatedUseCase {
    private final CreditCardChargeUseCase creditCardChargeUseCase;
    private final CreditCardPaymentUseCase creditCardPaymentUseCase;
    private final DebitCardPaymentUseCase debitCardPaymentUseCase;
    private final DebitCardPurchaseUseCase debitCardPurchaseUseCase;
    private final YankiSendPaymentUseCase yankiSendPaymentUseCase;

    public boolean isCardServiceResponsible(Transaction tx) {
        return switch (tx.type()) {
            case CREDIT_CARD_CHARGE,
                 CREDIT_CARD_PAYMENT,

                 //DEBIT CARD
                 DEBIT_CARD_PAYMENT,
                 DEBIT_CARD_PURCHASE
                    -> true;
            default -> false;
        };
    }

    public Completable execute(Transaction tx) {
        log.info("[CARD] Routing txId={} type={} to correct use case", tx.id(), tx.type());

        return switch (tx.type()) {
            case CREDIT_CARD_CHARGE -> creditCardChargeUseCase.execute(tx);
            case CREDIT_CARD_PAYMENT -> creditCardPaymentUseCase.execute(tx);
            case DEBIT_CARD_PAYMENT -> debitCardPaymentUseCase.execute(tx);
            case DEBIT_CARD_PURCHASE -> debitCardPurchaseUseCase.execute(tx);

            default -> {
                log.warn("[ACCOUNT] txId={} type={} ignored (not account responsibility)", tx.id(), tx.type());
                yield Completable.complete();
            }
        };
    }
}
