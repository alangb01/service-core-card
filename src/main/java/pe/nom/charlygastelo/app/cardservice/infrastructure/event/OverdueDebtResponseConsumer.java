package pe.nom.charlygastelo.app.cardservice.infrastructure.event;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import pe.nom.charlygastelo.app.shared.avro.dto.OverdueDebtResponseEvent;

@Component
@RequiredArgsConstructor
@Slf4j
public class OverdueDebtResponseConsumer {

    private final AvroJsonDeserializer deserializer;
    private final OverdueDebtResponseRegistry registry;

    @KafkaListener(
            topics = "${topic.overdue-debt-response}",
            groupId = "card-service")
    public void consume(String message) {

        log.info("[OverdueDebtResponseConsumer] Received raw message: {}", message);

        try {
            OverdueDebtResponseEvent event =
                    deserializer.deserialize(
                            message,
                            OverdueDebtResponseEvent.class,
                            OverdueDebtResponseEvent.getClassSchema()
                    );

            String correlationId = event.getCorrelationId().toString();
            Boolean hasDebt = event.getHasOverdueDebt();

            log.info("[OverdueDebtResponseConsumer] Parsed OverdueDebtResponseEvent. correlationId={}, hasDebt={}",
                    correlationId, hasDebt);

            registry.complete(event);

            log.info("[OverdueDebtResponseConsumer] Registry completed for correlationId={}", correlationId);

        }
        catch (Exception e) {
            log.error("[OverdueDebtResponseConsumer] Error processing OverdueDebtResponseEvent. rawMessage={}, " +
                            "error={}",
                    message, e.getMessage(), e);
        }
    }
}
