package pe.nom.charlygastelo.app.cardservice.application.usecase.transaction;

import org.springframework.stereotype.Component;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import pe.nom.charlygastelo.app.cardservice.domain.exception.BusinessException;
import pe.nom.charlygastelo.app.cardservice.domain.model.ProcessedTransaction;
import pe.nom.charlygastelo.app.cardservice.domain.model.Transaction;
import pe.nom.charlygastelo.app.cardservice.domain.port.event.DebitCardEventProducerPort;
import pe.nom.charlygastelo.app.cardservice.domain.port.repository.DebitCardRepositoryPort;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.event.TransactionEventProducer;

@Component
@RequiredArgsConstructor
@Slf4j
public class DebitCardPurchaseUseCase {

    private final DebitCardRepositoryPort debitCardRepository;
    private final DebitCardEventProducerPort debitCardProducer;
    private final TransactionEventProducer transactionProducer;

    public Completable execute(Transaction tx) {

        log.info("[CARD] Executing DEBIT_CARD_PURCHASE use case for txId={} amount={}",
                tx.id(), tx.amount());

        return Single.fromCallable(() -> {
                    tx.validateForDebitCardPurchase();
                    return tx;
                })
                .flatMap(transaction ->
                        debitCardRepository.findById(transaction.sourceProductId())
                                .switchIfEmpty(Single.error(new BusinessException("Debit card not found")))
                                .map(debitCard -> debitCard)
                                .flatMap(debitCardRepository::save)
                                .map(saved -> new ProcessedTransaction(transaction, null, null, saved))
                )
                .flatMapCompletable(processed ->
                        debitCardProducer.publishDebitCardPurchaseOccurred(
                                processed.debitCard(),
                                processed.transaction()
                        )
                )
                .doOnComplete(() ->
                        log.info("[CARD] DEBIT_CARD_PURCHASE completed for txId={}", tx.id())
                )
                .onErrorResumeNext(err -> {
                    log.error("[CARD] DEBIT_CARD_PURCHASE failed for txId={} reason={}",
                            tx.id(), err.getMessage());

                    return transactionProducer.publishTransactionFailed(
                                    tx.id(), tx.customerId(), err.getMessage())
                            .andThen(Completable.error(err));
                });
    }
}
