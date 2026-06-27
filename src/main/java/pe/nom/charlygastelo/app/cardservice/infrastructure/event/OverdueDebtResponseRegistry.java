package pe.nom.charlygastelo.app.cardservice.infrastructure.event;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleEmitter;
import lombok.extern.slf4j.Slf4j;
import pe.nom.charlygastelo.app.shared.avro.dto.OverdueDebtResponseEvent;

@Component
@Slf4j
public class OverdueDebtResponseRegistry {

    @Value("${overdue.debt.response.timeout:30}")
    private int timeout;

    private final Map<String, SingleEmitter<Boolean>> pendingRequests =
            new ConcurrentHashMap<>();

    public Single<Boolean> waitForResponse(String correlationId) {

        log.info("[OverdueDebtResponseRegistry] Waiting for response. correlationId={}, timeout={}s",
                correlationId, timeout);

        return Single.<Boolean>create(emitter -> {
                    pendingRequests.put(correlationId, emitter);
                    log.info("[OverdueDebtResponseRegistry] Registered pending request. correlationId={}", correlationId);
                })
                .timeout(timeout, TimeUnit.SECONDS)
                .doOnError(e ->
                        log.error("[OverdueDebtResponseRegistry] Timeout or error waiting for response. correlationId={}, error={}",
                                correlationId, e.getMessage(), e)
                )
                .doFinally(() -> {
                    pendingRequests.remove(correlationId);
                    log.info("[OverdueDebtResponseRegistry] Cleaned pending request. correlationId={}", correlationId);
                });
    }

    public void complete(OverdueDebtResponseEvent event) {

        String correlationId = event.getCorrelationId().toString();
        Boolean hasDebt = event.getHasOverdueDebt();

        log.info("[OverdueDebtResponseRegistry] Completing request. correlationId={}, hasDebt={}",
                correlationId, hasDebt);

        SingleEmitter<Boolean> emitter = pendingRequests.remove(correlationId);

        if (emitter == null) {
            log.warn("[OverdueDebtResponseRegistry] No pending request found for correlationId={}", correlationId);
            return;
        }

        emitter.onSuccess(hasDebt);

        log.info("[OverdueDebtResponseRegistry] Response delivered successfully. correlationId={}", correlationId);
    }
}
