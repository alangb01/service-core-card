package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.event;

import java.time.Instant;
import java.util.UUID;
import io.reactivex.rxjava3.core.Completable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.avro.specific.SpecificRecordBase;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import pe.nom.charlygastelo.app.cardservice.domain.model.CardStatus;
import pe.nom.charlygastelo.app.cardservice.domain.model.CreditCard;
import pe.nom.charlygastelo.app.cardservice.domain.model.DebitCard;
import pe.nom.charlygastelo.app.cardservice.domain.port.event.CardEventPublisherPort;
import pe.nom.charlygastelo.app.shared.avro.CreditCardCreatedEvent;
import pe.nom.charlygastelo.app.shared.avro.CreditCardStatusChangedEvent;
import pe.nom.charlygastelo.app.shared.avro.DebitCardCreatedEvent;
import pe.nom.charlygastelo.app.shared.avro.DebitCardStatusChangedEvent;

@Component
@RequiredArgsConstructor
@Slf4j
public class CardEventProducer implements CardEventPublisherPort {

    private final KafkaTemplate<String, SpecificRecordBase> kafkaTemplate;

    @Value("${topic.debit-card-created}")
    private String debitCardCreatedTopic;

    @Value("${topic.credit-card-created}")
    private String creditCardCreatedTopic;

    @Value("${topic.credit-card-status-changed}")
    private String creditCardUpdatedStatusTopic;

    @Value("${topic.debit-card-status-changed}")
    private String debitCardUpdatedStatusTopic;


    @Override
    public Completable publishDebitCardCreated(DebitCard debitCard) {
        DebitCardCreatedEvent event = DebitCardCreatedEvent.newBuilder()
                .setEventId(UUID.randomUUID().toString())
                .setOccurredAt(Instant.now())
                .setCardId(debitCard.getId())
                .setCustomerId(debitCard.getCustomerId())
                .setAccountId(debitCard.getAccountId())
                .setStatus(debitCard.getStatus().toString())
                .setPrimary(debitCard.getPrimary())
                .build();

        log.info("Publishing debit card created event. cardId={}, customerId={}",
                debitCard.getId(), debitCard.getCustomerId());

        return publish(debitCardCreatedTopic, debitCard.getId(), event);
    }



    @Override
    public Completable publishDebitCardStatusChanged(
            DebitCard debitCard,
            CardStatus previousStatus
    ) {
        DebitCardStatusChangedEvent event = DebitCardStatusChangedEvent.newBuilder()
                .setEventId(UUID.randomUUID().toString())
                .setOccurredAt(Instant.now())
                .setCardId(debitCard.getId())
                .setCustomerId(debitCard.getCustomerId())
                .setAccountId(debitCard.getAccountId())
                .setPreviousStatus(previousStatus.name())
                .setCurrentStatus(debitCard.getStatus().name())
                .build();

        log.info("Publishing debit card status changed event. cardId={}, previousStatus={}, currentStatus={}",
                debitCard.getId(), previousStatus, debitCard.getStatus());

        return publish(debitCardUpdatedStatusTopic, debitCard.getId(), event);
    }

    @Override
    public Completable publishCreditCardCreated(CreditCard creditCard) {
            CreditCardCreatedEvent event = CreditCardCreatedEvent.newBuilder()
                    .setEventId(UUID.randomUUID().toString())
                    .setOccurredAt(Instant.now())
                    .setCardId(creditCard.getId())
                    .setCustomerId(creditCard.getCustomerId())
                    .setCreditId(creditCard.getCreditId())
                    .setStatus(creditCard.getStatus().name())
                    .build();

            log.info("Publishing credit card created event. cardId={}, customerId={}",
                    creditCard.getId(), creditCard.getCustomerId());

            return publish(creditCardCreatedTopic, creditCard.getId(), event);
    }

    @Override
    public Completable publishCreditCardStatusChanged(
            CreditCard creditCard,
            CardStatus previousStatus
    ) {
        CreditCardStatusChangedEvent event = CreditCardStatusChangedEvent.newBuilder()
                .setEventId(UUID.randomUUID().toString())
                .setOccurredAt(Instant.now())
                .setCardId(creditCard.getId())
                .setCustomerId(creditCard.getCustomerId())
                .setCreditId(creditCard.getCreditId())
                .setPreviousStatus(previousStatus.name())
                .setCurrentStatus(creditCard.getStatus().name())
                .build();

        log.info("Publishing credit card status changed event. cardId={}, previousStatus={}, currentStatus={}",
                creditCard.getId(), previousStatus, creditCard.getStatus());

        return publish(creditCardUpdatedStatusTopic, creditCard.getId(), event);
    }

    public Completable publish(String topic, String key, SpecificRecordBase event) {
        return Completable.create(emitter -> {
            try {

                log.info("[CARD-EVENT] Preparing event. topic={}, key={}, eventType={}",
                        topic, key, event.getClass().getSimpleName());

                log.debug("[CARD-EVENT] Serializing event. key={}, event={}",
                        key, event);


                log.debug("[CARD-EVENT] Payload serialized successfully. key={}, payload={}",
                        key, event);

                kafkaTemplate.send(topic, key, event)
                        .whenComplete((result, error) -> {
                            if (error != null) {
                                log.error("[CARD-EVENT] Error sending event. topic={}, key={}, reason={}",
                                        topic, key, error.getMessage(), error);
                                emitter.onError(error);
                                return;
                            }

                            log.info("[CARD-EVENT] Event sent successfully. topic={}, key={}, partition={}, offset={}",
                                    topic,
                                    key,
                                    result.getRecordMetadata().partition(),
                                    result.getRecordMetadata().offset()
                            );

                            emitter.onComplete();
                        });

            } catch (Exception e) {
                log.error("[CARD-EVENT] Unexpected error serializing or sending event. topic={}, key={}, reason={}",
                        topic, key, e.getMessage(), e);
                emitter.onError(e);
            }
        });
    }

}