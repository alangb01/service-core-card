package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CardResponse(

        String id,
        String customerId,
        String accountId,
        String cardNumber,
        String type,
        String status,

        BigDecimal creditLimit,
        BigDecimal availableCredit,
        BigDecimal minCreditLimit,
        BigDecimal maxCreditLimit,

        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {
}