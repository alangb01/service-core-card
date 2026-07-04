package pe.nom.charlygastelo.app.cardservice.infrastructure.event;

import io.reactivex.rxjava3.core.Completable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import pe.nom.charlygastelo.app.cardservice.domain.model.CardStatus;
import pe.nom.charlygastelo.app.cardservice.domain.model.CreditCard;
import pe.nom.charlygastelo.app.cardservice.domain.model.DebitCard;
import pe.nom.charlygastelo.app.cardservice.domain.port.event.CardEventPublisherPort;
import pe.nom.charlygastelo.app.shared.avro.*;

import java.time.Instant;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class KafkaCardEventPublisherAdapter implements CardEventPublisherPort {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Override
    public Completable publishDebitCardCreated(DebitCard debitCard) {
        return Completable.fromAction(() -> {
            DebitCardCreatedEvent event = DebitCardCreatedEvent.newBuilder()
                    .setEventId(UUID.randomUUID().toString())
                    .setOccurredAt(Instant.now())
                    .setCardId(debitCard.getId())
                    .setCustomerId(debitCard.getCustomerId())
                    .setAccountId(debitCard.getAccountId())
                    .setStatus(debitCard.getStatus().toString())
                    .build();

            log.info("Publishing debit card created event. cardId={}, customerId={}",
                    debitCard.getId(), debitCard.getCustomerId());

            kafkaTemplate.send(CardTopics.DEBIT_CARD_CREATED, debitCard.getId(), event);
        });
    }

    @Override
    public Completable publishDebitCardStatusChanged(
            DebitCard debitCard,
            CardStatus previousStatus
    ) {
        return Completable.fromAction(() -> {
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

            kafkaTemplate.send(CardTopics.DEBIT_CARD_STATUS_CHANGED, debitCard.getId(), event);
        });
    }

    @Override
    public Completable publishCreditCardCreated(CreditCard creditCard) {
        return Completable.fromAction(() -> {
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

            kafkaTemplate.send(CardTopics.CREDIT_CARD_CREATED, creditCard.getId(), event);
        });
    }

    @Override
    public Completable publishCreditCardStatusChanged(
            CreditCard creditCard,
            CardStatus previousStatus
    ) {
        return Completable.fromAction(() -> {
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

            kafkaTemplate.send(CardTopics.CREDIT_CARD_STATUS_CHANGED, creditCard.getId(), event);
        });
    }
}