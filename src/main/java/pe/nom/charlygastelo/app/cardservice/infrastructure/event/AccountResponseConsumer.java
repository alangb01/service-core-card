package pe.nom.charlygastelo.app.cardservice.infrastructure.event;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import pe.nom.charlygastelo.app.shared.avro.dto.AccountResponseEvent;

@Component
@RequiredArgsConstructor
@Slf4j
public class AccountResponseConsumer {

    private final ObjectMapper objectMapper;
    private final AccountResponseRegistry registry;

    @KafkaListener(topics = "${topic.account-response}", groupId = "card-service")
    public void consumeAccountResponse(String message) {
        log.info("[AccountResponseConsumer] Received raw message: {}", message);

        try {
            AccountResponseEvent event =
                    objectMapper.readValue(message, AccountResponseEvent.class);

            log.info("[AccountResponseConsumer] Parsed AccountResponseEvent. correlationId={}, accountId={}, status={}",
                    event.getCorrelationId(),
                    event.getAccountId(),
                    event.getFound());

            registry.complete(event);

            log.info("[AccountResponseConsumer] Registry completed for correlationId={}",
                    event.getCorrelationId());

        }
        catch (Exception e) {
            log.error("[AccountResponseConsumer] Error processing AccountResponseEvent. rawMessage={}, error={}",
                    message,
                    e.getMessage(),
                    e);
        }
    }
}
