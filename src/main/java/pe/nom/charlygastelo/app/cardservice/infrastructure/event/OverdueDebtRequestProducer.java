package pe.nom.charlygastelo.app.cardservice.infrastructure.event;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import pe.nom.charlygastelo.app.shared.avro.dto.OverdueDebtRequestEvent;

@Component
@RequiredArgsConstructor
@Slf4j
public class OverdueDebtRequestProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final AvroJsonSerializer serializer;

    @Value("${topic.overdue-debt-request}")
    private String overdueDebtRequestTopic;

    public void send(String correlationId, OverdueDebtRequestEvent event) {
        try {
            String payload = serializer.serialize(event);

            log.info("[OverdueDebtRequestProducer] Preparing to send event. topic={}, correlationId={}, payload={}",
                    overdueDebtRequestTopic, correlationId, payload);

            kafkaTemplate.send(overdueDebtRequestTopic, correlationId, payload)
                    .whenComplete((result, error) -> {
                        if (error != null) {
                            log.error("[OverdueDebtRequestProducer] Error sending event. topic={}, correlationId={}, " +
                                            "error={}",
                                    overdueDebtRequestTopic, correlationId, error.getMessage(), error);
                        }
                        else {
                            log.info("[OverdueDebtRequestProducer] Event sent successfully. topic={}, correlationId={}, " +
                                            "partition={}, offset={}",
                                    overdueDebtRequestTopic,
                                    correlationId,
                                    result.getRecordMetadata().partition(),
                                    result.getRecordMetadata().offset());
                        }
                    });

        }
        catch (Exception e) {
            log.error("[OverdueDebtRequestProducer] Error serializing OverdueDebtRequestEvent. correlationId={}, " +
                            "error={}",
                    correlationId, e.getMessage(), e);
        }
    }
}
