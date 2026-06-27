package pe.nom.charlygastelo.app.cardservice.infrastructure.event;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Component;

import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import pe.nom.charlygastelo.app.cardservice.domain.port.CreditEventPort;
import pe.nom.charlygastelo.app.shared.avro.dto.OverdueDebtRequestEvent;

@Component
@RequiredArgsConstructor
public class CreditKafkaClient implements CreditEventPort {

    private final OverdueDebtRequestProducer overdueDebtRequestProducer;
    private final OverdueDebtResponseRegistry overdueDebtResponseRegistry;

    @Override
    public Single<Boolean> hasOverdueDebt(String customerId) {

        String correlationId = UUID.randomUUID().toString();

        OverdueDebtRequestEvent event =
                OverdueDebtRequestEvent.newBuilder()
                        .setEventId(UUID.randomUUID().toString())
                        .setEventType("OVERDUE_DEBT_REQUEST")
                        .setOccurredAt(Instant.now().toString())
                        .setVersion("1.0")
                        .setSource("card-service")
                        .setCorrelationId(correlationId)
                        .setCustomerId(customerId)
                        .build();

        return overdueDebtResponseRegistry
                .waitForResponse(correlationId)
                .doOnSubscribe(disposable ->
                        overdueDebtRequestProducer.send(correlationId, event)
                );
    }
}