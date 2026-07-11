package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.response;

import pe.nom.charlygastelo.app.cardservice.domain.model.CardStatus;
import pe.nom.charlygastelo.app.cardservice.domain.model.CreditCardType;

import java.time.Instant;

public record CreditCardResponse(
        String id,
        String customerId,
        String creditId,
        String cardNumber,
        CreditCardType type,
        CardStatus status,
        Instant createdAt,
        Instant updatedAt
) {
}