package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.client.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CreditResponse(
    String id,
    String customerId,
    String number,
    String type,
    String currency,
    BigDecimal balance,
    BigDecimal limit,
    BigDecimal available,
    LocalDateTime createdAt,
    LocalDateTime updatedAt,
    LocalDateTime closedAt,
    boolean active,
    String status
) { }
