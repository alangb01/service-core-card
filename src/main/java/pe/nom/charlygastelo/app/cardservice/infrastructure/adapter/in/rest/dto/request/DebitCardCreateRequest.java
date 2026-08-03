package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import pe.nom.charlygastelo.app.cardservice.domain.model.DebitCardType;

import java.math.BigDecimal;

public record DebitCardCreateRequest(
        @NotBlank(message = "Customer ID is required.")
        String customerId,
        @NotBlank(message = "Account ID is required.")
        String accountId,
        @NotBlank(message = "Currency is required.")
        String currency,
        @NotNull(message = "Type is required.")
        DebitCardType type
) {
}