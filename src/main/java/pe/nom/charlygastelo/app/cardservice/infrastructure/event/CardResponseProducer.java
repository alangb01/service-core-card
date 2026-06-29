package pe.nom.charlygastelo.app.cardservice.infrastructure.event;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import pe.nom.charlygastelo.app.shared.avro.dto.CardResponseEvent;

@Slf4j
@Component
@RequiredArgsConstructor
public class CardResponseProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final AvroJsonSerializer serializer;

    @Value("${topic.card-response}")
    private String cardResponseTopic;

    public void publish(String correlationId, CardResponseEvent event) {
        try {
            String payload = serializer.serialize(event);

            kafkaTemplate.send(cardResponseTopic, correlationId, payload)
                    .whenComplete((result, error) -> {
                        if (error != null) {
                            log.error("Error publishing CardResponseEvent. correlationId={}, reason={}",
                                    correlationId, error.getMessage(), error);
                            return;
                        }

                        log.info("CardResponseEvent published. correlationId={}, cardId={}, found={}",
                                correlationId, event.getCardId(), event.getFound());
                    });

        }
        catch (Exception e) {
            log.error("Error serializing CardResponseEvent. correlationId={}",
                    correlationId, e);
        }
    }
}