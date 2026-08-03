package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.event;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.CompletableSource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.avro.specific.SpecificRecordBase;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import pe.nom.charlygastelo.app.cardservice.domain.model.CardStatus;
import pe.nom.charlygastelo.app.cardservice.domain.model.CreditCard;
import pe.nom.charlygastelo.app.cardservice.domain.model.DebitCard;
import pe.nom.charlygastelo.app.cardservice.domain.model.Transaction;
import pe.nom.charlygastelo.app.cardservice.domain.port.event.CreditCardEventProducerPort;
import pe.nom.charlygastelo.app.cardservice.domain.port.event.DebitCardEventProducerPort;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.event.mapper.CardEventOutMapper;
import pe.nom.charlygastelo.app.shared.avro.CreditCardCreatedEvent;
import pe.nom.charlygastelo.app.shared.avro.CreditCardStatusChangedEvent;
import pe.nom.charlygastelo.app.shared.avro.dto.CreditCardChargeOccurredEvent;
import pe.nom.charlygastelo.app.shared.avro.dto.CreditCardPaymentOccurredEvent;

@Component
@Slf4j
public class CreditCardEventProducer extends BaseEventProducer
        implements CreditCardEventProducerPort {

    private final CardEventOutMapper mapper;

    public CreditCardEventProducer(
            KafkaTemplate<String, SpecificRecordBase> kafkaTemplate,
            CardEventOutMapper mapper
    ) {
        super(kafkaTemplate);
        this.mapper = mapper;
    }


    @Value("${topic.credit-card-created}")
    private String creditCardCreatedTopic;

    @Value("${topic.credit-card-status-changed}")
    private String creditCardUpdatedStatusTopic;

    @Value("${topic.credit-card-charge-occurred}")
    private String creditCardChargeOccurredTopic;

    @Value("${topic.credit-card-payment-occurred}")
    private String creditCardPaymentOccurredTopic;


    @Override
    public Completable publishCreditCardCreated(CreditCard creditCard) {
        log.info("Publishing credit card created event. cardId={}, customerId={}",
                    creditCard.getId(), creditCard.getCustomerId());
        CreditCardCreatedEvent event = mapper.toCreditCreatedEvent(creditCard);
        return publish(creditCardCreatedTopic, creditCard.getId(), event);
    }

    @Override
    public Completable publishCreditCardStatusChanged(
            CreditCard creditCard,
            CardStatus previousStatus
    ) {
        CreditCardStatusChangedEvent event = mapper.toCreditStatusChangedEvent(creditCard, previousStatus);

        log.info("Publishing credit card status changed event. cardId={}, previousStatus={}, currentStatus={}",
                creditCard.getId(), previousStatus, creditCard.getStatus());

        return publish(creditCardUpdatedStatusTopic, creditCard.getId(), event);
    }

    @Override
    public Completable publishCreditCardChargeOccurred(CreditCard creditCard, Transaction transaction) {
        log.info("Publishing credit card charge occurred event. cardId={}, transactionId={}",
                creditCard.getId(), transaction.id());
        CreditCardChargeOccurredEvent event=mapper.toCreditCardChargeOccurredEvent(creditCard, transaction);
        return publish(creditCardChargeOccurredTopic, creditCard.getId(), event);
    }

    @Override
    public Completable publishCreditCardPaymentOccurred(CreditCard creditCard, Transaction transaction) {
        log.info("Publishing credit card payment occurred event. cardId={}, transactionId={}",
                creditCard.getId(), transaction.id());

        CreditCardPaymentOccurredEvent event = mapper.toCreditCardPaymentOccurredEvent(creditCard, transaction);
        return publish(creditCardPaymentOccurredTopic, creditCard.getId(), event);
    }
}