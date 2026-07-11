package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import pe.nom.charlygastelo.app.cardservice.domain.model.CreditCardType;

import java.math.BigDecimal;

public record CreditCardCreateRequest(
        @NotBlank String customerId,      // ID del cliente (personal o empresarial)
        @NotNull BigDecimal limit, // límite de crédito solicitado
        @NotBlank String currency,        // moneda (ej: "PEN", "USD")
        @NotNull CreditCardType type         // "PERSONAL" o "BUSINESS"
) {
}