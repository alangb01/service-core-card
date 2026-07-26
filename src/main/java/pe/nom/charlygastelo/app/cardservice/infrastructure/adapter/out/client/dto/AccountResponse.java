package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.client.dto;

import pe.nom.charlygastelo.app.cardservice.domain.model.AccountType;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;

public record AccountResponse(
    String id,
    String customerId,
    String number,
    AccountType type,
    BigDecimal balance,
    String currency,
    Instant createdAt,
    Instant updatedAt,
    Instant closedAt,
    Boolean active,
    String status
) { }
