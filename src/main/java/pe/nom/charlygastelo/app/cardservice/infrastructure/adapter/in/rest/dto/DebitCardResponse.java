package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto;

import pe.nom.charlygastelo.app.cardservice.domain.model.CardStatus;

import java.time.Instant;

public record DebitCardResponse(

        String id,

        String customerId,

        String accountId,

        String maskedCardNumber,

        String holderName,

        CardStatus status,

        Boolean primary,

        Instant createdAt,

        Instant updatedAt

) {
}