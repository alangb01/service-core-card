package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.response;

import pe.nom.charlygastelo.app.cardservice.domain.model.CardStatus;

import java.time.Instant;

public record DebitCardResponse(
        String id,
        String customerId,
        String accountId,
        String cardNumber,
        CardStatus status,
        Boolean primary,
        Instant createdAt,
        Instant updatedAt

) {
}