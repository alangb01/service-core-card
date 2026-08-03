package pe.nom.charlygastelo.app.cardservice.application.usecase.transaction;

import org.springframework.stereotype.Component;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import pe.nom.charlygastelo.app.cardservice.domain.exception.BusinessException;
import pe.nom.charlygastelo.app.cardservice.domain.model.ProcessedTransaction;
import pe.nom.charlygastelo.app.cardservice.domain.model.Transaction;
import pe.nom.charlygastelo.app.cardservice.domain.port.event.CreditCardEventProducerPort;
import pe.nom.charlygastelo.app.cardservice.domain.port.repository.CreditCardRepositoryPort;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.event.TransactionEventProducer;

@Component
@RequiredArgsConstructor
@Slf4j
public class CreditCardChargeUseCase {
    private final CreditCardRepositoryPort creditCardRepository;
    private final CreditCardEventProducerPort creditCardProducer;
    private final TransactionEventProducer transactionProducer;

    public Completable execute(Transaction tx) {
        log.info("Executing credit card charge use case");
        return Single.fromCallable(() -> {
                    tx.validateForCreditCardCharge();
                    return tx;
                })
                .flatMap(transaction ->
                    creditCardRepository.findById(transaction.sourceProductId())
                        .switchIfEmpty(Single.error(new BusinessException("Credit card not found")))
                        .map(card -> card.charge(transaction.amount()))
                        .flatMap(creditCardRepository::save)
                        .map(saved -> new ProcessedTransaction(transaction, null, saved, null))
                )
                .flatMapCompletable(processed ->
                    creditCardProducer.publishCreditCardChargeOccurred(
                        processed.creditCard(),
                        processed.transaction()
                    )
                )
                .doOnComplete(() ->
                    log.info("[CARD] CREDIT_CARD_CHARGE completed for txId={}", tx.id())
                )
                .onErrorResumeNext(err -> {
                    log.error("[CARD] CREDIT_CARD_CHARGE failed for txId={} reason={}",
                            tx.id(), err.getMessage());

                    return transactionProducer.publishTransactionFailed(
                                tx.id(), tx.customerId(), err.getMessage())
                            .andThen(Completable.error(err));
                });
    }
}
