package pe.nom.charlygastelo.app.cardservice.infrastructure.event.mapper;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import pe.nom.charlygastelo.app.cardservice.domain.model.Card;
import pe.nom.charlygastelo.app.shared.avro.dto.CardBlockedEvent;
import pe.nom.charlygastelo.app.shared.avro.dto.CardCreatedEvent;
import pe.nom.charlygastelo.app.shared.avro.dto.CardDeletedEvent;
import pe.nom.charlygastelo.app.shared.avro.dto.CardUpdatedEvent;



@Component
@RequiredArgsConstructor
public class CardEventMapper {

    private final ObjectMapper objectMapper;


    public CardCreatedEvent toCardCreatedEvent(Card card) {

        return CardCreatedEvent.newBuilder()
                .setEventId(UUID.randomUUID().toString())
                .setEventType("CARD_CREATED")
                .setOccurredAt(Instant.now().toString())
                .setVersion("1.0")
                .setSource("card-service")
                .setCardId(card.id())
                .setCustomerId(card.customerId())
                .setAccountId(card.accountId())
                .setCardNumber(card.cardNumber())
                .setCardType(card.type().name())
                .setStatus(card.status().name())
                .build();
    }

    public CardUpdatedEvent toCardUpdatedEvent(Card card) {

        return CardUpdatedEvent.newBuilder()
                .setEventId(UUID.randomUUID().toString())
                .setEventType("CARD_UPDATED")
                .setOccurredAt(Instant.now().toString())
                .setVersion("1.0")
                .setSource("card-service")
                .setCardId(card.id())
                .setCustomerId(card.customerId())
                .setAccountId(card.accountId())
                .setCardNumber(card.cardNumber())
                .setCardType(card.type().name())
                .setStatus(card.status().name())
                .build();
    }

    public CardBlockedEvent toCardBlockedEvent(Card card) {

        return CardBlockedEvent.newBuilder()
                .setEventId(UUID.randomUUID().toString())
                .setEventType("CARD_BLOCKED")
                .setOccurredAt(Instant.now().toString())
                .setVersion("1.0")
                .setSource("card-service")
                .setCardId(card.id())
                .setCustomerId(card.customerId())
                .setStatus(card.status().name())
                .build();
    }

    public CardDeletedEvent toCardDeletedEvent(Card card) {

        return CardDeletedEvent.newBuilder()
                .setEventId(UUID.randomUUID().toString())
                .setEventType("CARD_DELETED")
                .setOccurredAt(Instant.now().toString())
                .setVersion("1.0")
                .setSource("card-service")
                .setCardId(card.id())
                .build();
    }

    public CardBlockedEvent toCardBlockedEvent(String json) {
        try {
            return objectMapper.readValue(json, CardBlockedEvent.class);
        }
        catch (Exception e) {
            throw new IllegalArgumentException("Invalid CardBlockedEvent payload", e);
        }
    }

    public CardDeletedEvent toCardDeletedEvent(String json) {
        try {
            return objectMapper.readValue(json, CardDeletedEvent.class);
        }
        catch (Exception e) {
            throw new IllegalArgumentException("Invalid CardDeletedEvent payload", e);
        }
    }
}