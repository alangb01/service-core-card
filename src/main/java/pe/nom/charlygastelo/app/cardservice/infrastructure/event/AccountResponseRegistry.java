package pe.nom.charlygastelo.app.cardservice.infrastructure.event;

import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleEmitter;
import pe.nom.charlygastelo.app.cardservice.domain.exception.AccountNotFoundException;
import pe.nom.charlygastelo.app.cardservice.domain.model.Account;
import pe.nom.charlygastelo.app.cardservice.domain.model.AccountType;
import pe.nom.charlygastelo.app.shared.avro.dto.AccountResponseEvent;




@Component
public class AccountResponseRegistry {
    @Value("${account.response.timeout:30}")
    private int timeout;

    private final Map<String, SingleEmitter<Account>> pendingRequests =
            new ConcurrentHashMap<>();

    public Single<Account> waitForResponse(String correlationId) {
        return Single.<Account>create(emitter ->
                pendingRequests.put(correlationId, emitter)
        ).timeout(timeout, TimeUnit.SECONDS)
                .doFinally(() -> pendingRequests.remove(correlationId));
    }

    public void complete(AccountResponseEvent event) {
        String correlationId = event.getCorrelationId().toString();

        SingleEmitter<Account> emitter =
                pendingRequests.remove(correlationId);

        if (emitter == null) {
            return;
        }

        if (!event.getFound()) {
            emitter.onError(new AccountNotFoundException("Account not found"));
            return;
        }

        Account account = new Account(
                event.getAccountId().toString(),
                event.getCustomerId().toString(),
                event.getNumber().toString(),
                AccountType.valueOf(event.getType().toString()),
                BigDecimal.valueOf(event.getBalance()),
                event.getActive()
        );

        emitter.onSuccess(account);
    }
}