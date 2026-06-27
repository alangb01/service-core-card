package pe.nom.charlygastelo.app.cardservice.infrastructure.event;

import org.apache.avro.specific.SpecificRecordBase;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import io.reactivex.rxjava3.core.Completable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import pe.nom.charlygastelo.app.cardservice.domain.model.Card;
import pe.nom.charlygastelo.app.cardservice.domain.port.CardProducerPort;
import pe.nom.charlygastelo.app.cardservice.infrastructure.event.mapper.CardEventMapper;

@Component
@RequiredArgsConstructor
@Slf4j
public class CardEventProducer implements CardProducerPort {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final AvroJsonSerializer avroJsonSerializer;
    private final CardEventMapper mapper;

    @Value("${topic.card-created}")
    private String cardCreatedTopic;

    @Value("${topic.card-updated}")
    private String cardUpdatedTopic;

    @Value("${topic.card-deleted}")
    private String cardDeletedTopic;

    @Value("${topic.card-blocked}")
    private String cardBlockedTopic;

    @Override
    public Completable publishCardCreated(Card card) {
        return publish(
                cardCreatedTopic,
                card.id(),
                mapper.toCardCreatedEvent(card)
        );
    }

    @Override
    public Completable publishCardUpdated(Card card) {
        return publish(
                cardUpdatedTopic,
                card.id(),
                mapper.toCardUpdatedEvent(card)
        );
    }

    @Override
    public Completable publishCardDeleted(Card card) {
        return publish(
                cardDeletedTopic,
                card.id(),
                mapper.toCardDeletedEvent(card)
        );
    }

    @Override
    public Completable publishCardBlocked(Card card) {
        return publish(
                cardBlockedTopic,
                card.id(),
                mapper.toCardBlockedEvent(card)
        );
    }

    private Completable publish(
            String topic,
            String key,
            SpecificRecordBase event) {

        return Completable.create(emitter -> {
            try {
                String payload = avroJsonSerializer.serialize(event);

                kafkaTemplate.send(topic, key, payload)
                        .whenComplete((result, error) -> {
                            if (error != null) {
                                log.error("Error sending event to topic {}: {}",
                                        topic, error.getMessage(), error);
                                emitter.onError(error);
                                return;
                            }

                            log.info("Event sent to topic {} with key {}", topic, key);
                            emitter.onComplete();
                        });

            }
            catch (Exception e) {
                emitter.onError(e);
            }
        });
    }
}