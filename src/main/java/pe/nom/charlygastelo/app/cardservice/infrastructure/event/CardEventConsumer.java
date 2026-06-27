package pe.nom.charlygastelo.app.cardservice.infrastructure.event;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import pe.nom.charlygastelo.app.cardservice.application.usecase.BlockCardUseCase;
import pe.nom.charlygastelo.app.cardservice.application.usecase.DeleteCardUseCase;
import pe.nom.charlygastelo.app.cardservice.infrastructure.event.mapper.CardEventMapper;

@Slf4j
@Component
@RequiredArgsConstructor
public class CardEventConsumer {

    private final CardEventMapper mapper;
    private final BlockCardUseCase blockCardUseCase;
    private final DeleteCardUseCase deleteCardUseCase;

    // -----------------------------
    // CARD BLOCKED EVENT
    // -----------------------------
    @KafkaListener(topics = "${topic.card-blocked}", groupId = "card-service")
    public void consumeCardBlocked(String message) {
        log.info("Received CardBlockedEvent: {}", message);

        Single.fromCallable(() -> mapper.toCardBlockedEvent(message))
                .flatMapCompletable(event -> blockCardUseCase.execute(event.getCardId().toString()))
                .subscribe(
                        () -> log.info("CardBlockedEvent processed successfully"),
                        error -> log.error("Error processing CardBlockedEvent: {}", error.getMessage(), error)
                );
    }


    // -----------------------------
    // CARD DELETED EVENT
    // -----------------------------
    @KafkaListener(topics = "${topic.card-deleted}", groupId = "card-service")
    public void consumeCardDeleted(String message) {
        log.info("Received CardDeletedEvent: {}", message);

        Single.fromCallable(() -> mapper.toCardDeletedEvent(message))
                .flatMapCompletable(event -> deleteCardUseCase.execute(event.getCardId().toString()))
                .subscribe(
                        () -> log.info("CardDeletedEvent processed successfully"),
                        error -> log.error("Error processing CardDeletedEvent: {}", error.getMessage(), error)
                );
    }
}
