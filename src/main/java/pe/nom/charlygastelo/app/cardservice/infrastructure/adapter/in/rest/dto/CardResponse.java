package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto;

import java.time.LocalDateTime;

public record CardResponse(
        String id,
        String customerId,
        String accountId,
        String cardNumber,
        String type,
        String status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
