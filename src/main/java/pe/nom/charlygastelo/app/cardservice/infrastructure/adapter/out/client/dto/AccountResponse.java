package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.client.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;

public record AccountResponse(
    String id,
    String customerId,
    String number,
    String type,
    BigDecimal balance,
    String currency,
    Instant createdAt,
    Instant updatedAt,
    Instant closedAt,
    boolean active,
    String status
) { }
