package pe.nom.charlygastelo.app.cardservice.infrastructure.event;


import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import pe.nom.charlygastelo.app.cardservice.domain.port.CardRepositoryPort;
import pe.nom.charlygastelo.app.cardservice.infrastructure.event.mapper.CardEventMapper;
import pe.nom.charlygastelo.app.shared.avro.dto.CardRequestEvent;

@Slf4j
@Component
@RequiredArgsConstructor
public class CardRequestConsumer {

    private final AvroJsonDeserializer deserializer;
    private final CardRepositoryPort repository;
    private final CardResponseProducer responseProducer;
    private final CardEventMapper mapper;

    @KafkaListener(
            topics = "${topic.card-request}",
            groupId = "card-service")
    public void consume(String message) {
        try {
            CardRequestEvent event =
                    deserializer.deserialize(
                            message,
                            CardRequestEvent.class,
                            CardRequestEvent.getClassSchema()
                    );

            String correlationId = event.getCorrelationId().toString();
            String cardId = event.getCardId().toString();

            log.info("CardRequestEvent received. correlationId={}, cardId={}",
                    correlationId, cardId);

            repository.findById(cardId)
                    .subscribe(
                            card -> responseProducer.publish(
                                    correlationId,
                                    mapper.toCardResponseEvent(card, correlationId)
                            ),
                            error -> {
                                log.error("Error searching card. correlationId={}, cardId={}, reason={}",
                                        correlationId, cardId, error.getMessage(), error);

                                responseProducer.publish(
                                        correlationId,
                                        mapper.toCardNotFoundEvent(cardId, correlationId)
                                );
                            },
                            () -> {
                                log.warn("Card not found. correlationId={}, cardId={}",
                                        correlationId, cardId);

                                responseProducer.publish(
                                        correlationId,
                                        mapper.toCardNotFoundEvent(cardId, correlationId)
                                );
                            }
                    );

        }
        catch (Exception e) {
            log.error("Error processing CardRequestEvent. reason={}", e.getMessage(), e);
        }
    }
}