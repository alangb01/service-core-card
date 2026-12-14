package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.event;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import pe.nom.charlygastelo.app.cardservice.application.usecase.transaction.ProcessTransactionCreatedUseCase;
import pe.nom.charlygastelo.app.cardservice.domain.model.Transaction;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.event.mapper.TransactionEventConsumerMapper;
import pe.nom.charlygastelo.app.shared.avro.dto.TransactionCreatedEvent;

@Component
@RequiredArgsConstructor
@Slf4j
public class TransactionCreatedConsumer {

    private final ProcessTransactionCreatedUseCase processTransactionUseCase;
    private final TransactionEventConsumerMapper transactionMapper;

    @KafkaListener(
            topics = "${topic.transaction-created}",
            groupId = "card-service"
    )
    public void consume(TransactionCreatedEvent event) {
        try {
            Transaction tx = transactionMapper.toDomain(event);

            log.info("[CARD] Received TRANSACTION_CREATED txId={}, type={}", tx.id(), tx.type());
            log.debug("[CARD] Received TRANSACTION_CREATED event={}", event);
            if (!processTransactionUseCase.isCardServiceResponsible(tx)) {
                log.info("[CARD] Ignoring txId={} type={} (not card responsibility)", tx.id(), tx.type());
                return;
            }

            processTransactionUseCase.execute(tx).subscribe();
        } catch (Exception ex) {
            log.error("[CARD] Fatal error: {}", ex.getMessage());
        }
    }
}
