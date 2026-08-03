package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import pe.nom.charlygastelo.app.cardservice.application.usecase.usecase.FindDebitCardUseCase;
import pe.nom.charlygastelo.app.cardservice.domain.port.event.DebitCardEventProducerPort;
import pe.nom.charlygastelo.app.shared.avro.dto.DebitCardRequestEvent;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
@Slf4j
public class DebitCardRequestConsumer {
    private final FindDebitCardUseCase findDebitCardUseCase;
    private final DebitCardEventProducerPort debitCardProducer;

    @KafkaListener(
            topics = "${topic.debit-card-request}",
            groupId = "debitCard-service"
    )

    public void consumeDebitCardRequest(DebitCardRequestEvent event) {
        log.info("[DEBIT CARD-REQUEST] Message received from Kafka.");

        try {
            log.debug("[DEBIT CARD-REQUEST] Deserializing Debit CardRequestEvent. rawMessage={}", event.toString());



            String correlationId = event.getCorrelationId().toString();
            String debitCardId = event.getDebitCardId().toString();

            log.info("[DEBIT CARD-REQUEST] Event deserialized successfully. correlationId={}, debitCardId={}",
                    correlationId, debitCardId);

            findDebitCardUseCase.findById(debitCardId)
                    .subscribe(
                            debitCard -> {
                                log.info("[DEBIT CARD-REQUEST] Debit Card found. correlationId={}, debitCardId={}",
                                        correlationId, debitCardId);

                                debitCardProducer.publishDebitCardResponse(
                                        correlationId,debitCard
                                ).subscribe();

                                log.info("[DEBIT CARD-RESPONSE] Debit CardResponseEvent published. " +
                                                "correlationId={}, debitCardId={}",
                                        correlationId, debitCardId);
                            },
                            error -> {
                                log.error("[DEBIT CARD-REQUEST] Error searching debitCard. correlationId={}, " +
                                                "debitCardId={}, reason={}",
                                        correlationId, debitCardId, error.getMessage(), error);

                                debitCardProducer.publishDebitCardNotFoundResponse(
                                        correlationId, debitCardId, error.getMessage()
                                ).subscribe();

                                log.warn("[DEBIT CARD-RESPONSE] Debit CardNotFoundEvent published due to error. " +
                                                "correlationId={}, debitCardId={}",
                                        correlationId, debitCardId);
                            },
                            () -> {
                                log.warn("[DEBIT CARD-REQUEST] Debit Card not found. correlationId={}, debitCardId={}",
                                        correlationId, debitCardId);

                                debitCardProducer.publishDebitCardNotFoundResponse(
                                        correlationId, debitCardId, "Exception"
                                ).subscribe();

                                log.info("[DEBIT CARD-RESPONSE] Debit CardNotFoundEvent published. " +
                                                "correlationId={}, debitCardId={}",
                                        correlationId, debitCardId);
                            }
                    );

        } catch (Exception e) {
            log.error("[DEBIT CARD-REQUEST] Fatal error processing DebitCardRequestEvent. reason={}", e.getMessage(), e);
        }
    }
}
