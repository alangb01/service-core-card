package pe.nom.charlygastelo.app.cardservice.infrastructure.event.mapper;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import pe.nom.charlygastelo.app.cardservice.domain.model.Card;
import pe.nom.charlygastelo.app.shared.avro.dto.*;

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
                .setCardId(value(card.id()))
                .setCustomerId(value(card.customerId()))
                .setAccountId(value(card.accountId()))
                .setCardNumber(value(card.cardNumber()))
                .setCardType(card.type().name())
                .setStatus(card.status().name())
                .setCreditLimit(toDouble(card.creditLimit()))
                .setAvailableCredit(toDouble(card.availableCredit()))
                .setMinCreditLimit(toDouble(card.minCreditLimit()))
                .setMaxCreditLimit(toDouble(card.maxCreditLimit()))
                .build();
    }

    public CardUpdatedEvent toCardUpdatedEvent(Card card) {
        return CardUpdatedEvent.newBuilder()
                .setEventId(UUID.randomUUID().toString())
                .setEventType("CARD_UPDATED")
                .setOccurredAt(Instant.now().toString())
                .setVersion("1.0")
                .setSource("card-service")
                .setCardId(value(card.id()))
                .setCustomerId(value(card.customerId()))
                .setAccountId(value(card.accountId()))
                .setCardNumber(value(card.cardNumber()))
                .setCardType(card.type().name())
                .setStatus(card.status().name())
                .setCreditLimit(toDouble(card.creditLimit()))
                .setAvailableCredit(toDouble(card.availableCredit()))
                .setMinCreditLimit(toDouble(card.minCreditLimit()))
                .setMaxCreditLimit(toDouble(card.maxCreditLimit()))
                .build();
    }

    public CardBlockedEvent toCardBlockedEvent(Card card) {
        return CardBlockedEvent.newBuilder()
                .setEventId(UUID.randomUUID().toString())
                .setEventType("CARD_BLOCKED")
                .setOccurredAt(Instant.now().toString())
                .setVersion("1.0")
                .setSource("card-service")
                .setCardId(value(card.id()))
                .setCustomerId(value(card.customerId()))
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
                .setCardId(value(card.id()))
                .build();
    }

    public CardResponseEvent toCardResponseEvent(Card card, String correlationId) {
        return CardResponseEvent.newBuilder()
                .setEventId(UUID.randomUUID().toString())
                .setEventType("CARD_RESPONSE")
                .setOccurredAt(Instant.now().toString())
                .setVersion("1.0")
                .setSource("card-service")
                .setCorrelationId(value(correlationId))
                .setFound(true)
                .setCardId(value(card.id()))
                .setCustomerId(value(card.customerId()))
                .setAccountId(value(card.accountId()))
                .setCardNumber(value(card.cardNumber()))
                .setCardType(card.type().name())
                .setStatus(card.status().name())
                .setCreditLimit(toDouble(card.creditLimit()))
                .setAvailableCredit(toDouble(card.availableCredit()))
                .setMinCreditLimit(toDouble(card.minCreditLimit()))
                .setMaxCreditLimit(toDouble(card.maxCreditLimit()))
                .build();
    }

    public CardResponseEvent toCardNotFoundEvent(String cardId, String correlationId) {
        return CardResponseEvent.newBuilder()
                .setEventId(UUID.randomUUID().toString())
                .setEventType("CARD_RESPONSE")
                .setOccurredAt(Instant.now().toString())
                .setVersion("1.0")
                .setSource("card-service")
                .setCorrelationId(value(correlationId))
                .setFound(false)
                .setCardId(value(cardId))
                .setCustomerId("")
                .setAccountId("")
                .setCardNumber("")
                .setCardType("")
                .setStatus("")
                .setCreditLimit(0.0)
                .setAvailableCredit(0.0)
                .setMinCreditLimit(0.0)
                .setMaxCreditLimit(0.0)
                .build();
    }

    public CardBlockedEvent toCardBlockedEvent(String json) {
        try {
            return objectMapper.readValue(json, CardBlockedEvent.class);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid CardBlockedEvent payload", e);
        }
    }

    public CardDeletedEvent toCardDeletedEvent(String json) {
        try {
            return objectMapper.readValue(json, CardDeletedEvent.class);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid CardDeletedEvent payload", e);
        }
    }

    private String value(String value) {
        return value == null ? "" : value;
    }

    private double toDouble(java.math.BigDecimal value) {
        return value == null ? 0.0 : value.doubleValue();
    }
}