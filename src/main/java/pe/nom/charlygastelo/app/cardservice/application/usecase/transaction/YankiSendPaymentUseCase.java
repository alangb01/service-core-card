package pe.nom.charlygastelo.app.cardservice.application.usecase.transaction;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import pe.nom.charlygastelo.app.cardservice.domain.exception.BusinessException;
import pe.nom.charlygastelo.app.cardservice.domain.model.ProcessedTransaction;
import pe.nom.charlygastelo.app.cardservice.domain.model.ProcessedYankiTransaction;
import pe.nom.charlygastelo.app.cardservice.domain.model.Transaction;
import pe.nom.charlygastelo.app.cardservice.domain.port.event.DebitCardEventProducerPort;
import pe.nom.charlygastelo.app.cardservice.domain.port.repository.DebitCardRepositoryPort;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.event.TransactionEventProducer;

@Component
@RequiredArgsConstructor
@Slf4j
public class YankiSendPaymentUseCase {

    private final DebitCardRepositoryPort debitCardRepository;
    private final DebitCardEventProducerPort debitCardProducer;
    private final TransactionEventProducer transactionProducer;

    /*
    * Debe validar datos de tarjeta y obtener la cuenta asociada, tanto para source como target y derivar a account
    * SINO DEVOLVER FAILED A TRANSACTION
    * */
    public Completable execute(Transaction tx) {
        log.info("[CARD] Executing YANKI SEND use case for txId={} amount={}",
                tx.id(), tx.amount());

        return Single.fromCallable(() -> {
                    tx.validateForYankiSendPayment();
                    return tx;
                })

                // 1. Validar tarjeta origen
                .flatMap(transaction ->
                    debitCardRepository.findById(transaction.sourceProductId())
                        .switchIfEmpty(Single.error(new BusinessException("Source debit card not found")))
                        .map(sourceCard -> new ProcessedYankiTransaction(transaction,sourceCard,null))
                )

                // 2. Validar tarjeta destino
                .flatMap(processed ->
                    debitCardRepository.findById(processed.transaction().targetProductId())
                        .switchIfEmpty(Single.error(new BusinessException("Target debit card not found")))
                        .map(targetCard -> new ProcessedYankiTransaction(
                            processed.transaction(),
                            processed.sourceDebitCard(),
                            targetCard
                        ))
                )

                // 3. Resolver cuentas asociadas
                .flatMap(processed -> {
                    String sourceAccountId = processed.sourceDebitCard().getAccountId();;
                    String targetAccountId = processed.targetDebitCard().getAccountId();

                    if (sourceAccountId == null ) {
                        return Single.error(new BusinessException("Associated source account not found"));
                    }

                    if(targetAccountId == null) {
                        return Single.error(new BusinessException("Associated target account not found"));
                    }

                    return Single.just(new ProcessedYankiTransaction(
                            processed.transaction(),
                            processed.sourceDebitCard(),
                            processed.sourceDebitCard()
                    ));
                })

                // 4. Publicar evento a Transaction: cuentas resueltas
                .flatMapCompletable(processed ->
                        debitCardProducer.publishDebitCardAccountsResolved(
                                processed.transaction(),
                                processed.sourceDebitCard(),
                                processed.targetDebitCard()
                        )
                )

                .doOnComplete(() ->
                        log.info("[CARD] DEBIT_CARD_ACCOUNTS_RESOLVED completed for txId={}", tx.id())
                )

                // 5. Manejo de errores → devolver FAILED a Transaction
                .onErrorResumeNext(err -> {
                    log.error("[CARD] YANKI SEND failed for txId={} reason={}",
                            tx.id(), err.getMessage());

                    return transactionProducer.publishTransactionFailed(
                                    tx.id(), tx.customerId(), err.getMessage())
                            .andThen(Completable.error(err));
                });
    }

}
