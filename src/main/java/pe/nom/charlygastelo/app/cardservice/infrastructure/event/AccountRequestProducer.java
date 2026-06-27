package pe.nom.charlygastelo.app.cardservice.infrastructure.event;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import pe.nom.charlygastelo.app.shared.avro.dto.AccountRequestEvent;

@Component
@RequiredArgsConstructor
@Slf4j
public class AccountRequestProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final AvroJsonSerializer avroJsonSerializer;

    @Value("${topic.account-request}")
    private String customerRequestTopic;

    public void send(String correlationId, AccountRequestEvent event) {
        try {
            String payload = avroJsonSerializer.serialize(event);

            log.info("[AccountRequestProducer] Preparing to send event. topic={}, correlationId={}, payload={}",
                    customerRequestTopic, correlationId, payload);

            kafkaTemplate.send(customerRequestTopic, correlationId, payload)
                    .whenComplete((result, error) -> {
                        if (error != null) {
                            log.error("[AccountRequestProducer] Error sending event. topic={}, correlationId={}, error={}",
                                    customerRequestTopic, correlationId, error.getMessage(), error);
                        }
                        else {
                            log.info("[AccountRequestProducer] Event sent successfully. topic={}, " +
                                            "correlationId={}, partition={}, offset={}",
                                    customerRequestTopic,
                                    correlationId,
                                    result.getRecordMetadata().partition(),
                                    result.getRecordMetadata().offset());
                        }
                    });

        }
        catch (Exception e) {
            log.error("[AccountRequestProducer] Error serializing event. correlationId={}, error={}",
                    correlationId, e.getMessage(), e);
        }
    }
}
