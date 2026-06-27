package pe.nom.charlygastelo.app.cardservice.infrastructure.event;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Component;

import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import pe.nom.charlygastelo.app.cardservice.domain.model.Account;
import pe.nom.charlygastelo.app.cardservice.domain.port.AccountEventPort;
import pe.nom.charlygastelo.app.shared.avro.dto.AccountRequestEvent;



@Component
@RequiredArgsConstructor
public class AccountKafkaClient implements AccountEventPort {

    private final AccountRequestProducer producer;
    private final AccountResponseRegistry registry;

    @Override
    public Single<Account> requestAccountById(String accountId) {

        String correlationId = UUID.randomUUID().toString();

        AccountRequestEvent event = AccountRequestEvent.newBuilder()
                .setEventId(UUID.randomUUID().toString())
                .setEventType("CUSTOMER_REQUEST")
                .setOccurredAt(Instant.now().toString())
                .setVersion("1.0")
                .setSource("card-service")
                .setCorrelationId(correlationId)
                .setAccountId(accountId)
                .build();

        producer.send(correlationId, event);

        return registry.waitForResponse(correlationId);
    }
}