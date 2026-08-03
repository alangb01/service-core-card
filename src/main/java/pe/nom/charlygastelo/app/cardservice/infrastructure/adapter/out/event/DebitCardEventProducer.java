package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.event;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.CompletableSource;
import lombok.extern.slf4j.Slf4j;
import org.apache.avro.specific.SpecificRecordBase;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import pe.nom.charlygastelo.app.cardservice.domain.model.CardStatus;
import pe.nom.charlygastelo.app.cardservice.domain.model.DebitCard;
import pe.nom.charlygastelo.app.cardservice.domain.model.Transaction;
import pe.nom.charlygastelo.app.cardservice.domain.port.event.DebitCardEventProducerPort;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.event.mapper.CardEventOutMapper;
import pe.nom.charlygastelo.app.shared.avro.DebitCardCreatedEvent;
import pe.nom.charlygastelo.app.shared.avro.DebitCardStatusChangedEvent;
import pe.nom.charlygastelo.app.shared.avro.dto.DebitCardAccountsResolvedEvent;
import pe.nom.charlygastelo.app.shared.avro.dto.DebitCardPaymentOccurredEvent;
import pe.nom.charlygastelo.app.shared.avro.dto.DebitCardPurchaseOccurredEvent;
import pe.nom.charlygastelo.app.shared.avro.dto.DebitCardResponseEvent;

@Component
@Slf4j
public class DebitCardEventProducer extends BaseEventProducer
        implements DebitCardEventProducerPort {

    private final CardEventOutMapper mapper;

    public DebitCardEventProducer(
            KafkaTemplate<String, SpecificRecordBase> kafkaTemplate,
            CardEventOutMapper mapper
    ) {
        super(kafkaTemplate);
        this.mapper = mapper;
    }

    @Value("${topic.debit-card-created}")
    private String debitCardCreatedTopic;

    @Value("${topic.debit-card-status-changed}")
    private String debitCardUpdatedStatusTopic;

    //LEDGER
    @Value("${topic.debit-card-purchase-occurred}")
    private String debitCardPurchaseOccurredTopic;

    @Value("${topic.debit-card-payment-occurred}")
    private String debitCardPaymentOccurredTopic;

    @Value("${topic.debit-card-response}")
    private String debitCardResponseTopic;

    @Value("${topic.debit-card-accounts-resolved}")
    private String debitCardAccountsResolvedTopic;

    @Override
    public Completable publishDebitCardCreated(DebitCard debitCard) {
        log.info("Publishing debit card created event. cardId={}, customerId={}",
                debitCard.getId(), debitCard.getCustomerId());
        DebitCardCreatedEvent event = mapper.toDebitCardCreatedEvent(debitCard);
        return publish(debitCardCreatedTopic, debitCard.getId(), event);
    }

    @Override
    public Completable publishDebitCardStatusChanged(
            DebitCard debitCard,
            CardStatus previousStatus
    ) {
        log.info("Publishing debit card status changed event. cardId={}, previousStatus={}, currentStatus={}",
                debitCard.getId(), previousStatus, debitCard.getStatus());
        DebitCardStatusChangedEvent event = mapper.toDebitStatusChangedEvent(debitCard, previousStatus);

        return publish(debitCardUpdatedStatusTopic, debitCard.getId(), event);
    }

    @Override
    public Completable publishDebitCardResponse(String correlationId, DebitCard debitCard) {
        DebitCardResponseEvent event = mapper.toDebitCardResponseEvent(correlationId,debitCard);

        return publish(debitCardResponseTopic, debitCard.getId(), event);
    }

    @Override
    public Completable publishDebitCardNotFoundResponse(String correlationId, String debitCardId, String reason) {
        DebitCardResponseEvent event= mapper.toDebitCardNotFoundResponseEvent(correlationId,reason);

        return publish(debitCardResponseTopic, debitCardId, event);
    }

    @Override
    public CompletableSource publishDebitCardPaymentOccurred(DebitCard debitCard, Transaction transaction) {
        log.info("Publishing debit card payment occurred event. cardId={}, transactionId={}",
                debitCard.getId(), transaction.id());

        DebitCardPaymentOccurredEvent event = mapper.toDebitCardPaymentOccurredEvent(debitCard, transaction);
        return publish(debitCardPaymentOccurredTopic, debitCard.getId(), event);
    }

    @Override
    public CompletableSource publishDebitCardPurchaseOccurred(DebitCard debitCard, Transaction transaction) {
        DebitCardPurchaseOccurredEvent event = mapper.toDebitCardPurchaseOccurredEvent(debitCard, transaction);
        return publish(debitCardPurchaseOccurredTopic, debitCard.getId(), event);
    }

    @Override
    public CompletableSource publishDebitCardAccountsResolved(Transaction transaction, DebitCard sourceDebitCard, DebitCard targetDebitCard) {
        DebitCardAccountsResolvedEvent event = mapper.toDebitCardAccountsResolvedEvent( transaction, sourceDebitCard, targetDebitCard);
        return publish(debitCardAccountsResolvedTopic, transaction.id(), event);
    }
}